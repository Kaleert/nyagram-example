package com.example.weatherbot.command;

import com.example.weatherbot.service.WeatherService;
import com.kaleert.nyagram.api.objects.replykeyboard.InlineKeyboardMarkup;
import com.kaleert.nyagram.command.BotCommand;
import com.kaleert.nyagram.command.CommandArgument;
import com.kaleert.nyagram.command.CommandContext;
import com.kaleert.nyagram.command.CommandHandler;
import com.kaleert.nyagram.util.keyboard.InlineKeyboardBuilder;
import lombok.RequiredArgsConstructor;

@BotCommand(description = "Узнать погоду")
@RequiredArgsConstructor
public class WeatherCommand {

    private final WeatherService weatherService;

    // Алиасы для обработки нажатий кнопок из главного меню
    // Триггерится на: /weather, "погода"
    @CommandHandler(value = "/weather", aliases = {"погода"})
    public void handle(
            CommandContext ctx, 
            // Аргумент optional, чтобы мы могли сами обработать его отсутствие
            @CommandArgument(value = "city", required = false) String city
    ) {

        // 1. Если города всё еще нет - показываем справку
        if (city == null || city.isBlank()) {
            ctx.reply("""
                ℹ️ <b>Как пользоваться:</b>
                
                Пиши: <code>/weather Лондон</code>
                Или просто: <code>погода Париж</code>
                """);
            return;
        }

        // 2. Логика получения погоды
        String forecast = weatherService.getWeather(city);
        
        // Кнопка обновления (Callback)
        InlineKeyboardMarkup keyboard = InlineKeyboardBuilder.create()
                .button("🔄 Обновить", "weather:refresh:" + city)
                .build();

        ctx.reply(forecast, "HTML", null, keyboard);
    }
}