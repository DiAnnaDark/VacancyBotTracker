package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

public class NotificationMenuCommand {

    private final TelegramClient client;

    public NotificationMenuCommand(TelegramClient client) {
        this.client = client;
    }

    public void show(Update update) {

        EditMessageText edit = EditMessageText.builder()
                .chatId(update.getCallbackQuery().getMessage().getChatId())
                .messageId(update.getCallbackQuery().getMessage().getMessageId())
                .text("""
                        Выберите время уведомления
                        или введите вручную командой:
                        /notify 14 30
                        """)
                .replyMarkup(
                        InlineKeyboardMarkup.builder()
                                .keyboard(List.of(
                                        row("12:00", "notify_12_00"),
                                        row("15:00", "notify_15_00"),
                                        row("17:00", "notify_17_00"),
                                        row("19:00", "notify_19_00"),
                                        row("21:00", "notify_21_00")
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

    private InlineKeyboardRow row(String text, String data) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        row.add(InlineKeyboardButton.builder().text(text).callbackData(data).build());
        return row;
    }
}

