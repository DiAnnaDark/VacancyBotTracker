package ru.vacancytracker.bot.repository;

import ru.vacancytracker.bot.model.User;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserRepository {

    private final Map<Long, User> users = new HashMap<>();

    public Optional<User> findByChatId(long chatId) {
        return Optional.ofNullable(users.get(chatId));
    }

    public User getOrCreate(long chatId) {
        return users.computeIfAbsent(
                chatId,
                id -> new User(id, "UTC")
        );
    }

    public void save(User user) {
        users.put(user.getChatId(), user);
    }

    public Collection<User> getAll() {
        return java.util.List.copyOf(users.values());
    }

    public void deleteByChatId(long chatId) {
        users.remove(chatId);
    }

    public boolean exists(long chatId) {
        return users.containsKey(chatId);
    }
}


