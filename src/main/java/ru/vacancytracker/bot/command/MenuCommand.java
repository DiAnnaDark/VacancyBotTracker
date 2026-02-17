package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.vacancytracker.bot.model.User;
import ru.vacancytracker.bot.service.UserService;

import java.util.List;

public class MenuCommand implements Command {

    private final TelegramClient client;
    private final UserService userService;

    public MenuCommand(TelegramClient client, UserService userService) {
        this.client = client;
        this.userService = userService;
    }

    @Override
    public void execute(Update update) {

        long chatId = extractChatId(update);
        User user = userService.get(chatId);

        String regionText = user.getRegionIndex() == null
                ? "Регион"
                : "Регион [" + user.getRegionIndex() + "]";

        String expText = user.getMinExperience() == null
                ? "Минимальный опыт"
                : experienceLabel(user.getMinExperience());

        String salaryText = user.getMinSalary() == null
                ? "Минимальная зарплата"
                : "Минимальная зарплата [" + user.getMinSalary() + " ₽]";

        String keywordText = (user.getKeyword() == null || user.getKeyword().isBlank())
                ? "Слово для поиска"
                : "Слово [" + user.getKeyword() + "]";

        String notifyText = user.getNotifyHour() == null
                ? "Настройки нотификации"
                : String.format("Уведомления [%02d:%02d]",
                user.getNotifyHour(), user.getNotifyMinute());

        SendMessage msg = SendMessage.builder()
                .chatId(chatId)
                .text("""
                        Задайте критерии поиска и время нотификации.
                        Затем нажмите «Готово» или введите команду /ready.
                        """)

                .replyMarkup(buildMenu(regionText, expText, salaryText, keywordText, notifyText))
                .build();

        try {
            client.execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private long extractChatId(Update update) {
        if (update.hasMessage()) return update.getMessage().getChatId();
        return update.getCallbackQuery().getMessage().getChatId();
    }

    private InlineKeyboardMarkup buildMenu(String region, String exp, String salary, String keyword, String notifyText) {
        return InlineKeyboardMarkup.builder()
                .keyboard(List.of(
                        row(btn(region, "menu_region")),
                        row(btn(exp, "menu_experience")),
                        row(btn(salary, "menu_salary")),
                        row(btn(keyword, "menu_keyword")),
                        row(btn(notifyText, "menu_notify")),
                        row(btn("Готово", "menu_ready"))
                ))
                .build();
    }

    private InlineKeyboardRow row(InlineKeyboardButton b) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        row.add(b);
        return row;
    }

    private InlineKeyboardButton btn(String text, String data) {
        return InlineKeyboardButton.builder()
                .text(text)
                .callbackData(data)
                .build();
    }

    private String experienceLabel(int value) {
        return switch (value) {
            case 0 -> "Минимальный опыт [без опыта]";
            case 1 -> "Минимальный опыт [от 1 года]";
            case 3 -> "Минимальный опыт [от 3 лет]";
            case 5 -> "Минимальный опыт [от 5 лет]";
            default -> "Минимальный опыт";
        };
    }
}









