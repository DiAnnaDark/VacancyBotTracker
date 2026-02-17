package ru.vacancytracker.bot.config;

public interface ConfigReader {

    default Config read() {
        String token = System.getenv("BOT_TOKEN");
        return new Config(token);
    }
}

