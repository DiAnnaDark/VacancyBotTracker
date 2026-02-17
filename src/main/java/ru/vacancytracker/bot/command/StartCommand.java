package ru.vacancytracker.bot.command;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.vacancytracker.bot.model.User;
import ru.vacancytracker.bot.service.UserService;

import java.util.List;

public class StartCommand implements Command {

    private final TelegramClient client;
    private final UserService userService;

    public StartCommand(TelegramClient client, UserService userService) {
        this.client = client;
        this.userService = userService;
    }

    @Override
    public void execute(Update update) {

        long chatId = update.getMessage().getChatId();

        User user = userService.get(chatId);

        String text;

        if (user.getRegionIndex() == null && user.getMinExperience() == null) {
            text = """
                    Приветствую!
                    Это бот по подбору вакансий.

                    Настройте параметры поиска.
                    Затем нажмите «Меню», чтобы начать.
                    """;
        } else {
            text = """
                    С возвращением!
                    Ваши настройки уже сохранены.
                    Можете изменить их через меню.
                    """;
        }

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .replyMarkup(mainMenuKeyboard())
                .build();

        try {
            client.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private InlineKeyboardMarkup mainMenuKeyboard() {
        return InlineKeyboardMarkup.builder()
                .keyboard(List.of(
                        row(button("Меню", "menu"))
                ))
                .build();
    }

    private InlineKeyboardRow row(InlineKeyboardButton button) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        row.add(button);
        return row;
    }

    private InlineKeyboardButton button(String text, String callback) {
        return InlineKeyboardButton.builder()
                .text(text)
                .callbackData(callback)
                .build();
    }
}




