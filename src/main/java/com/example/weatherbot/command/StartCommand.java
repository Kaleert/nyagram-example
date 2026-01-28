package com.example.weatherbot.command;

import com.kaleert.nyagram.api.objects.User;
import com.kaleert.nyagram.api.objects.replykeyboard.ReplyKeyboardMarkup;
import com.kaleert.nyagram.command.BotCommand;
import com.kaleert.nyagram.command.CommandContext;
import com.kaleert.nyagram.command.CommandHandler;
import com.kaleert.nyagram.util.TextUtil;
import com.kaleert.nyagram.util.keyboard.ReplyKeyboardBuilder;
import lombok.RequiredArgsConstructor;

@BotCommand(value = "/start", description = "Запуск и главное меню")
@RequiredArgsConstructor
public class StartCommand {

    @CommandHandler
    public void handle(CommandContext ctx) {
        User user = ctx.getTelegramUser();
        String name = TextUtil.escapeHtml(user.getFirstName());

        // Создаем удобную клавиатуру под полем ввода
        ReplyKeyboardMarkup keyboard = ReplyKeyboardBuilder.create()
                .button("📝 Подписаться")     // Триггер для FSM
                .button("❓ Справка")         // Триггер для HelpCommand
                .resize()
                .build();

        ctx.reply(
            String.format("Привет, <b>%s</b>! 👋\n\nЯ <b>WeatherBot</b>. Я умею показывать погоду и присылать прогнозы по расписанию.\n\nЖми кнопки или пиши команды!", name),
            "HTML",
            null,
            keyboard
        );
    }
}