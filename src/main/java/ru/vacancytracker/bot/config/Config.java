package ru.vacancytracker.bot.config;

public record Config(String botToken) {

    public Config {
        if (botToken == null || botToken.isBlank()) {
            throw new IllegalStateException("BOT_TOKEN is not set");
        }
    }
}

