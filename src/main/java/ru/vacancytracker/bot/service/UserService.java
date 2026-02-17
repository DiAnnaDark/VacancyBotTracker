package ru.vacancytracker.bot.service;

import ru.vacancytracker.bot.model.User;
import ru.vacancytracker.bot.repository.UserRepository;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.*;

public class UserService {

    private final UserRepository repository;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final Map<Long, ScheduledFuture<?>> scheduledJobs = new ConcurrentHashMap<>();

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User get(long chatId) {
        return repository.getOrCreate(chatId);
    }

    public void setRegion(long chatId, int regionIndex) {
        User user = repository.getOrCreate(chatId);
        user.setRegionIndex(regionIndex);
        repository.save(user);
    }

    public void setMinExperience(long chatId, Integer experience) {
        User user = repository.getOrCreate(chatId);
        user.setMinExperience(experience);
        repository.save(user);
    }

    public void setMinSalary(long chatId, Integer salary) {
        User user = repository.getOrCreate(chatId);
        user.setMinSalary(salary);
        repository.save(user);
    }

    public void startKeywordInput(long chatId) {
        User user = repository.getOrCreate(chatId);
        user.setWaitingForKeywordInput(true);
        repository.save(user);
    }

    public boolean isWaitingForKeywordInput(long chatId) {
        return repository.getOrCreate(chatId).isWaitingForKeywordInput();
    }

    public void setKeyword(long chatId, String keyword) {
        User user = repository.getOrCreate(chatId);
        user.setKeyword(keyword);
        user.setWaitingForKeywordInput(false);
        repository.save(user);
    }

    public void cancelKeywordInput(long chatId) {
        User user = repository.getOrCreate(chatId);
        user.setWaitingForKeywordInput(false);
        repository.save(user);
    }

    public void startNotifyInput(long chatId) {
        User user = repository.getOrCreate(chatId);
        user.setWaitingForNotifyInput(true);
        repository.save(user);
    }

    public void setNotifyTime(long chatId, int hour, int minute) {
        User user = repository.getOrCreate(chatId);
        user.setNotifyTime(hour, minute);
        user.setWaitingForNotifyInput(false);
        repository.save(user);
    }

    public boolean isWaitingForNotifyInput(long chatId) {
        return repository.getOrCreate(chatId).isWaitingForNotifyInput();
    }

    public boolean scheduleDailyJob(long chatId, Runnable action) {
        User user = repository.getOrCreate(chatId);

        Integer h = user.getNotifyHour();
        Integer m = user.getNotifyMinute();

        if (h == null || m == null) {
            return false;
        }

        cancelDailyJob(chatId);

        ZoneId zone = resolveUserZone(user);
        long initialDelayMs = computeDelayToNextRun(zone, h, m);
        long periodMs = TimeUnit.DAYS.toMillis(1);

        ScheduledFuture<?> future =
                scheduler.scheduleAtFixedRate(action, initialDelayMs, periodMs, TimeUnit.MILLISECONDS);

        scheduledJobs.put(chatId, future);
        return true;
    }

    public void cancelDailyJob(long chatId) {
        ScheduledFuture<?> f = scheduledJobs.remove(chatId);
        if (f != null) {
            f.cancel(false);
        }
    }

    public boolean hasDailyJob(long chatId) {
        ScheduledFuture<?> f = scheduledJobs.get(chatId);
        return f != null && !f.isCancelled();
    }

    public void resetUserData(long chatId) {
        cancelDailyJob(chatId);

        User user = repository.getOrCreate(chatId);

        user.setRegionIndex(null);
        user.setMinExperience(null);
        user.setMinSalary(null);
        user.setKeyword(null);

        user.setNotifyTime(null, null);

        user.setWaitingForKeywordInput(false);
        user.setWaitingForNotifyInput(false);

        repository.save(user);
    }

    public void clearUser(long chatId) {
        cancelDailyJob(chatId);

        resetUserData(chatId);

    }

    public void shutdown() {
        scheduler.shutdownNow();
        scheduledJobs.clear();
    }

    private ZoneId resolveUserZone(User user) {
        try {
            String tz = user.getTimezone();
            if (tz == null || tz.isBlank()) return ZoneId.of("UTC");
            return ZoneId.of(tz);
        } catch (Exception e) {
            return ZoneId.of("UTC");
        }
    }

    private long computeDelayToNextRun(ZoneId zone, int hour, int minute) {
        ZonedDateTime now = ZonedDateTime.now(zone);
        ZonedDateTime next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0);

        if (!next.isAfter(now)) {
            next = next.plusDays(1);
        }

        return Duration.between(now, next).toMillis();
    }

    public Collection<User> getAll() {
        return repository.getAll();
    }
}






