package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.vacancytracker.bot.service.UserService;

import java.util.HashMap;
import java.util.Map;

public class CommandDispatcher {

    private final Map<String, Command> commands = new HashMap<>();
    private final Command unknownCommand;

    public CommandDispatcher(TelegramClient client, UserService userService) {

        commands.put("/start", new StartCommand(client, userService));
        commands.put("/menu", new MenuCommand(client, userService));
        commands.put("/ready", new ReadyCommand(client, userService));

        unknownCommand = update -> {};
    }

    public void handle(String text, Update update) {
        String command = text.split("\\s+")[0].toLowerCase();
        commands.getOrDefault(command, unknownCommand).execute(update);
    }
}




