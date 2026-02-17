package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

public class KeywordMenuCommand {

    private final TelegramClient client;

    public KeywordMenuCommand(TelegramClient client) {
        this.client = client;
    }

    public void askForKeyword(Update update) {

        var message = update.getCallbackQuery().getMessage();

        EditMessageText edit = EditMessageText.builder()
                .chatId(message.getChatId())
                .messageId(message.getMessageId())
                .text("""
                        Выберите ключевое слово или введите своё.
                        
                        Например:
                        /keyword java
                        """)
                .replyMarkup(
                        InlineKeyboardMarkup.builder()
                                .keyboard(List.of(
                                        row("Java", "keyword_pick_java"),
                                        row("Инженер-программист", "keyword_pick_инженер-программист"),
                                        row("Стажировка Java", "keyword_pick_стажировка"),
                                        row("Программист-стажёр", "keyword_pick_программист-стажёр"),
                                        row("Developer", "keyword_pick_developer"),
                                        row("Software engineer", "keyword_pick_software_engineer")
                                ))
                                .build()
                )
                .build();

        try {
            client.execute(edit);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private InlineKeyboardRow row(String text, String callback) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        row.add(InlineKeyboardButton.builder()
                .text(text)
                .callbackData(callback)
                .build());
        return row;
    }
}

