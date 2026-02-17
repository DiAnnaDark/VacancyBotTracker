package ru.vacancytracker.bot.service;

import ru.vacancytracker.bot.model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.concurrent.*;

public class NotificationScheduler {

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final UserService userService;
    private final VacancySearchService searchService;
    private final NotificationSender sender;

    private final Map<Long, LocalDate> lastSentDateByChat = new ConcurrentHashMap<>();

    public NotificationScheduler(UserService userService,
                                 VacancySearchService searchService,
                                 NotificationSender sender) {
        this.userService = userService;
        this.searchService = searchService;
        this.sender = sender;
    }

    public void start() {
        executor.scheduleAtFixedRate(this::checkUsers, 10, 60, TimeUnit.SECONDS);
    }

    private void checkUsers() {
        for (User user : userService.getAll()) {

            if (user.getNotifyHour() == null || user.getNotifyMinute() == null) continue;

            LocalTime now = LocalTime.now();
            if (now.getHour() == user.getNotifyHour()
                    && now.getMinute() == user.getNotifyMinute()) {

                LocalDate today = LocalDate.now();
                LocalDate last = lastSentDateByChat.get(user.getChatId());
                if (today.equals(last)) {
                    continue;
                }

                var vacancies = searchService.searchVacancies(
                        user.getRegionIndex(),
                        user.getMinExperience(),
                        user.getMinSalary(),
                        user.getKeyword()
                );

                sender.sendVacancies(user, vacancies);

                lastSentDateByChat.put(user.getChatId(), today);
            }
        }
    }

    public void clearUser(long chatId) {
        lastSentDateByChat.remove(chatId);
        sender.clearCache(chatId);
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}

