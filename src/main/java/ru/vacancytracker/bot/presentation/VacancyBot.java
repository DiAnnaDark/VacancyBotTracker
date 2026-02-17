package ru.vacancytracker.bot.presentation;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.vacancytracker.bot.command.*;
import ru.vacancytracker.bot.repository.RegionRepository;
import ru.vacancytracker.bot.repository.UserRepository;
import ru.vacancytracker.bot.service.RegionService;
import ru.vacancytracker.bot.service.UserService;

import ru.vacancytracker.bot.service.NotificationScheduler;
import ru.vacancytracker.bot.service.NotificationSender;
import ru.vacancytracker.bot.service.VacancySearchService;

import java.util.List;

public class VacancyBot implements LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient client;
    private final CommandDispatcher dispatcher;

    private final RegionMenuCommand regionMenu;
    private final ExperienceMenuCommand experienceMenu;
    private final SalaryMenuCommand salaryMenu;
    private final KeywordMenuCommand keywordMenu;
    private final NotificationMenuCommand notificationMenu;

    private final UserService userService;
    private final UserRepository userRepository;
    private final NotificationScheduler scheduler;
    private final NotificationSender notificationSender;

    public VacancyBot(String token) {

        this.client = new OkHttpTelegramClient(token);

        this.userRepository = new UserRepository();
        RegionRepository regionRepository = new RegionRepository();

        this.userService = new UserService(userRepository);
        RegionService regionService = new RegionService(regionRepository);

        this.dispatcher = new CommandDispatcher(client, userService);

        this.regionMenu = new RegionMenuCommand(client, regionService);
        this.experienceMenu = new ExperienceMenuCommand(client);
        this.salaryMenu = new SalaryMenuCommand(client);
        this.keywordMenu = new KeywordMenuCommand(client);
        this.notificationMenu = new NotificationMenuCommand(client);

        this.notificationSender = new NotificationSender(client);

        this.scheduler =
                new NotificationScheduler(
                        userService,
                        new VacancySearchService(),
                        notificationSender
                );

        this.scheduler.start();
    }

    @Override
    public void consume(Update update) {

        if (update.hasCallbackQuery()) {
            String data = update.getCallbackQuery().getData();
            long chatId = update.getCallbackQuery().getMessage().getChatId();

            if ("menu".equals(data) || "menu_main".equals(data)) {
                dispatcher.handle("/menu", update);
                return;
            }

            if ("menu_ready".equals(data)) {
                dispatcher.handle("/ready", update);
                return;
            }

            if (data.startsWith("vac_page_")) {
                try {
                    int page = Integer.parseInt(data.substring("vac_page_".length()));
                    notificationSender.sendCachedPage(chatId, page);
                } catch (NumberFormatException ignored) {
                }
                return;
            }

            if ("stop_yes".equals(data)) {

                userService.resetUserData(chatId);

                send(chatId, """
                        Вся информация, связанная с вашими данными, будет удалена.
                        Благодарим за использование Vacancy Tracker Bot!
                        """);
                return;
            }

            if ("stop_no".equals(data)) {
                send(chatId, "Хорошо, Продолжаем пользоваться Vacancy Tracker Bot!");
                return;
            }

            if (data.equals("menu_region")) {
                regionMenu.show(update, 0);
                return;
            }

            if (data.startsWith("region_page_")) {
                regionMenu.show(update, Integer.parseInt(data.substring("region_page_".length())));
                return;
            }

            if (data.startsWith("region_pick_")) {
                int idx = Integer.parseInt(data.substring("region_pick_".length()));
                userService.setRegion(chatId, idx + 1);
                dispatcher.handle("/menu", update);
                return;
            }

            if (data.equals("menu_experience")) {
                experienceMenu.show(update);
                return;
            }

            if (data.startsWith("exp_pick_")) {
                userService.setMinExperience(chatId,
                        parseNullableInt(data.substring("exp_pick_".length())));
                dispatcher.handle("/menu", update);
                return;
            }

            if (data.equals("menu_salary")) {
                salaryMenu.show(update);
                return;
            }

            if (data.startsWith("salary_pick_")) {
                userService.setMinSalary(chatId,
                        parseNullableInt(data.substring("salary_pick_".length())));
                dispatcher.handle("/menu", update);
                return;
            }

            if (data.equals("menu_keyword")) {
                userService.startKeywordInput(chatId);
                keywordMenu.askForKeyword(update);
                return;
            }

            if (data.startsWith("keyword_pick_")) {
                userService.setKeyword(chatId, data.substring("keyword_pick_".length()));
                dispatcher.handle("/menu", update);
                return;
            }

            if (data.equals("menu_notify")) {
                notificationMenu.show(update);
                return;
            }

            if (data.startsWith("notify_")) {
                String[] p = data.substring("notify_".length()).split("_");
                int hour = Integer.parseInt(p[0]);
                int minute = Integer.parseInt(p[1]);
                userService.setNotifyTime(chatId, hour, minute);
                dispatcher.handle("/menu", update);
                return;
            }
        }

        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText().trim();
            long chatId = update.getMessage().getChatId();

            if (text.equalsIgnoreCase("меню")) {
                dispatcher.handle("/menu", update);
                return;
            }

            if (text.equalsIgnoreCase("/ready")) {
                dispatcher.handle("/ready", update);
                return;
            }

            if (text.equalsIgnoreCase("/stop")) {
                askStopConfirm(chatId);
                return;
            }

            if (text.toLowerCase().startsWith("/keyword")) {
                String keyword = text.replaceFirst("(?i)^/keyword\\s*", "").trim();
                if (!keyword.isBlank()) {
                    userService.setKeyword(chatId, keyword);
                }
                dispatcher.handle("/menu", update);
                return;
            }

            if (userService.isWaitingForKeywordInput(chatId)) {

                if (text.startsWith("/")) {
                    userService.cancelKeywordInput(chatId);
                    dispatcher.handle(text, update);
                    return;
                }

                userService.setKeyword(chatId, text);
                dispatcher.handle("/menu", update);
                return;
            }

            if (text.startsWith("/notify")) {
                String[] parts = text.replaceFirst("(?i)/notify", "").trim().split("\\s+");
                if (parts.length == 2) {
                    try {
                        int h = Integer.parseInt(parts[0]);
                        int m = Integer.parseInt(parts[1]);
                        userService.setNotifyTime(chatId, h, m);
                    } catch (NumberFormatException ignored) {
                    }
                }
                dispatcher.handle("/menu", update);
                return;
            }

            if (text.startsWith("/")) {
                dispatcher.handle(text, update);
            }
        }
    }

    private Integer parseNullableInt(String value) {
        return "null".equals(value) ? null : Integer.parseInt(value);
    }

    private void send(long chatId, String text) {
        try {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text(text)
                            .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void askStopConfirm(long chatId) {
        InlineKeyboardMarkup kb = InlineKeyboardMarkup.builder()
                .keyboard(List.of(
                        row(btn("Да", "stop_yes"), btn("Нет", "stop_no"))
                ))
                .build();

        try {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text("""
                                    Вся информация, связанная с вашими данными, будет удалена!
                                    Вы уверены?
                                    """)
                            .replyMarkup(kb)
                            .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private InlineKeyboardRow row(InlineKeyboardButton... buttons) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        row.addAll(List.of(buttons));
        return row;
    }

    private InlineKeyboardButton btn(String text, String data) {
        return InlineKeyboardButton.builder()
                .text(text)
                .callbackData(data)
                .build();
    }
}












