package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.vacancytracker.bot.service.RegionService;

import java.util.ArrayList;
import java.util.List;

public class RegionMenuCommand {

    private final TelegramClient client;
    private final RegionService service;

    public RegionMenuCommand(TelegramClient client, RegionService service) {
        this.client = client;
        this.service = service;
    }

    public void show(Update update, int page) {
        var cq = update.getCallbackQuery();
        long chatId = cq.getMessage().getChatId();
        int messageId = cq.getMessage().getMessageId();

        List<InlineKeyboardRow> rows = new ArrayList<>();

        List<String> regions = service.page(page);
        for (int i = 0; i < regions.size(); i++) {
            InlineKeyboardRow row = new InlineKeyboardRow();
            row.add(InlineKeyboardButton.builder()
                    .text((page * 10 + i + 1) + ". " + regions.get(i))
                    .callbackData("region_pick_" + (page * 10 + i))
                    .build());
            rows.add(row);
        }

        InlineKeyboardRow nav = new InlineKeyboardRow();
        if (service.hasPrev(page)) {
            nav.add(InlineKeyboardButton.builder()
                    .text("Предыдущие 10")
                    .callbackData("region_page_" + (page - 1))
                    .build());
        }
        if (service.hasNext(page)) {
            nav.add(InlineKeyboardButton.builder()
                    .text("Следующие 10")
                    .callbackData("region_page_" + (page + 1))
                    .build());
        }
        if (!nav.isEmpty()) rows.add(nav);

        EditMessageText edit = EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text("Выбирайте регион:")
                .replyMarkup(InlineKeyboardMarkup.builder().keyboard(rows).build())
                .build();

        try {
            client.execute(edit);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}


