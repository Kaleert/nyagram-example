package com.example.weatherbot.command;

import com.kaleert.nyagram.command.BotCommand;
import com.kaleert.nyagram.command.CommandContext;
import com.kaleert.nyagram.command.CommandHandler;
import com.kaleert.nyagram.util.HelpGenerator;
import lombok.RequiredArgsConstructor;

// Алиас "❓ Справка" нужен, чтобы реагировать на кнопку клавиатуры
@BotCommand(description = "Список команд")
@RequiredArgsConstructor
public class HelpCommand {

    private final HelpGenerator helpGenerator;

    @CommandHandler(value = "/help", aliases = {"❓ Справка", "помощь"})
    public void showHelp(CommandContext ctx) {
        // Генерирует текст с учетом прав доступа пользователя (Admin/User)
        String helpText = helpGenerator.generate(ctx.getTelegramUser());
        
        ctx.reply("🤖 <b>Доступные команды:</b>\n\n" + helpText);
    }
}