package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.vacancytracker.bot.model.User;
import ru.vacancytracker.bot.service.UserService;

public class ReadyCommand implements Command {

    private final TelegramClient client;
    private final UserService userService;

    public ReadyCommand(TelegramClient client, UserService userService) {
        this.client = client;
        this.userService = userService;
    }

    @Override
    public void execute(Update update) {

        long chatId = extractChatId(update);
        User user = userService.get(chatId);

        if (user.getNotifyHour() == null || user.getNotifyMinute() == null) {
            send(chatId, """
                    Не задано время нотификации!
                    Задайте его, нажав кнопку ниже «Настройки нотификации»
                    или командой /notify 14 30
                    """);
            return;
        }

        boolean scheduled = userService.scheduleDailyJob(chatId, () -> {

        });


        if (!scheduled) {
            send(chatId, "Не удалось запланировать задачу: проверьте время нотификации.");
            return;
        }

        String time = String.format("%02d:%02d", user.getNotifyHour(), user.getNotifyMinute());

        String regionLine = user.getRegionIndex() == null
                ? "Код региона: не задан"
                : "Код региона: " + user.getRegionIndex();

        String salaryLine = user.getMinSalary() == null
                ? "Минимальная зарплата: не задана"
                : "Минимальная зарплата: " + user.getMinSalary();

        String expLine = user.getMinExperience() == null
                ? "Минимальный опыт: не задан"
                : "Минимальный опыт: " + experienceText(user.getMinExperience());

        String keywordLine = (user.getKeyword() == null || user.getKeyword().isBlank())
                ? "Ключевые слова: не заданы"
                : "Ключевые слова: " + user.getKeyword();

        send(chatId, String.format("""
                Запланировано выполнение задачи нотификации о найденных вакансиях на %s.
                Будут искаться новые вакансии по следующим параметрам:
                
                %s
                %s
                %s
                %s
                """, time, regionLine, salaryLine, expLine, keywordLine));
    }

    private long extractChatId(Update update) {

        if (update != null && update.hasMessage() && update.getMessage() != null) {
            return update.getMessage().getChatId();
        }
        if (update != null && update.hasCallbackQuery()
                && update.getCallbackQuery().getMessage() != null) {
            return update.getCallbackQuery().getMessage().getChatId();
        }

        return 0L;
    }

    private void send(long chatId, String text) {
        if (chatId == 0L) return;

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

    private String experienceText(Integer exp) {
        return switch (exp) {
            case 0 -> "без опыта";
            case 1 -> "от 1 года";
            case 3 -> "от 3 лет";
            case 5 -> "от 5 лет";
            default -> "не указано";
        };
    }
}



