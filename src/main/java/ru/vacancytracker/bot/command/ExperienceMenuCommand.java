package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

public class ExperienceMenuCommand {

    private final TelegramClient client;

    public ExperienceMenuCommand(TelegramClient client) {
        this.client = client;
    }

    public void show(Update update) {
        var cq = update.getCallbackQuery();

        EditMessageText edit = EditMessageText.builder()
                .chatId(cq.getMessage().getChatId())
                .messageId(cq.getMessage().getMessageId())
                .text("Выберите минимальный опыт:")
                .replyMarkup(
                        InlineKeyboardMarkup.builder().keyboard(List.of(
                                row("Не учитывать", "exp_pick_null"),
                                row("Без опыта", "exp_pick_0"),
                                row("От 1 года", "exp_pick_1"),
                                row("От 3 лет", "exp_pick_3"),
                                row("От 5 лет", "exp_pick_5")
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

