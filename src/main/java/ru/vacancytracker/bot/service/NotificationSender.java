package ru.vacancytracker.bot.service;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.vacancytracker.bot.model.User;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class NotificationSender {

    private static final int PAGE_SIZE = 10;
    private final TelegramClient client;
    private final Map<Long, CacheEntry> cache = new ConcurrentHashMap<>();

    public NotificationSender(TelegramClient client) {
        this.client = client;
    }

    public void sendVacancies(User user, List<String> vacancies) {
        if (vacancies == null || vacancies.isEmpty()) return;

        cache.put(user.getChatId(), new CacheEntry(new ArrayList<>(vacancies), Instant.now()));

        sendVacanciesPage(user.getChatId(), 0);
    }

    public void sendVacanciesPage(long chatId, int page) {
        CacheEntry entry = cache.get(chatId);
        if (entry == null || entry.vacancies.isEmpty()) return;

        List<String> vacancies = entry.vacancies;

        int total = vacancies.size();
        int totalPages = (int) Math.ceil(total / (double) PAGE_SIZE);

        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;

        int from = page * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, total);

        StringBuilder text = new StringBuilder();
        text.append("Найденные вакансии ")
                .append("(").append(from + 1).append("-").append(to).append(" из ").append(total).append(")")
                .append(":\n\n");

        for (int i = from; i < to; i++) {
            text.append(vacancies.get(i)).append("\n\n");
        }

        InlineKeyboardMarkup markup = null;

        if (totalPages > 1) {
            markup = buildPager(page, totalPages);
        }

        try {
            client.execute(
                    SendMessage.builder()
                            .chatId(chatId)
                            .text(text.toString())
                            .replyMarkup(markup)
                            .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean hasCache(long chatId) {
        CacheEntry entry = cache.get(chatId);
        return entry != null && entry.vacancies != null && !entry.vacancies.isEmpty();
    }

    public void sendCachedPage(long chatId, int page) {
        sendVacanciesPage(chatId, page);
    }

    public void clearCache(long chatId) {
        cache.remove(chatId);
    }

    private InlineKeyboardMarkup buildPager(int page, int totalPages) {
        InlineKeyboardRow row = new InlineKeyboardRow();

        if (page > 0) {
            row.add(InlineKeyboardButton.builder()
                    .text("Предыдущие 10")
                    .callbackData("vac_page_" + (page - 1))
                    .build());
        }

        if (page < totalPages - 1) {
            row.add(InlineKeyboardButton.builder()
                    .text("Следующие 10")
                    .callbackData("vac_page_" + (page + 1))
                    .build());
        }

        return InlineKeyboardMarkup.builder()
                .keyboard(List.of(row))
                .build();
    }

    private static class CacheEntry {
        private final List<String> vacancies;
        private final Instant createdAt;

        private CacheEntry(List<String> vacancies, Instant createdAt) {
            this.vacancies = vacancies;
            this.createdAt = createdAt;
        }
    }
}

