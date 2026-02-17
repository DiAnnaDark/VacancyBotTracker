package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

public class SalaryMenuCommand {

    private final TelegramClient client;

    public SalaryMenuCommand(TelegramClient client) {
        this.client = client;
    }

    public void show(Update update) {
        EditMessageText edit = EditMessageText.builder()
                .chatId(update.getCallbackQuery().getMessage().getChatId())
                .messageId(update.getCallbackQuery().getMessage().getMessageId())
                .text("Выберите минимальную зарплату:")
                .replyMarkup(
                        InlineKeyboardMarkup.builder().keyboard(List.of(
                                row("Не учитывать", "salary_pick_null"),
                                row("от 50 000", "salary_pick_50000"),
                                row("от 100 000", "salary_pick_100000"),
                                row("от 150 000", "salary_pick_150000"),
                                row("от 200 000", "salary_pick_200000")
                        )).build()
                )
                .build();

        try {
            client.execute(edit);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private InlineKeyboardRow row(String text, String data) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        row.add(InlineKeyboardButton.builder().text(text).callbackData(data).build());
        return row;
    }
}


