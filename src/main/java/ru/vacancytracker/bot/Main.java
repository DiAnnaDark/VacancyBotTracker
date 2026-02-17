package ru.vacancytracker.bot;

import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import ru.vacancytracker.bot.config.Config;
import ru.vacancytracker.bot.config.ConfigReader;
import ru.vacancytracker.bot.presentation.VacancyBot;

public class Main {

    public static void main(String[] args) {

        Config config = new ConfigReader() {}.read();

        System.out.println("Vacancy Bot Tracker started");
        System.out.println("Bot token loaded: " + !config.botToken().isBlank());

        try (TelegramBotsLongPollingApplication app =
                     new TelegramBotsLongPollingApplication()) {

            app.registerBot(config.botToken(), new VacancyBot(config.botToken()));


            System.out.println("Telegram bot is running and listening...");

            Thread.currentThread().join();

        } catch (Exception e) {
            throw new RuntimeException("Failed to start Telegram bot", e);
        }
    }
}
