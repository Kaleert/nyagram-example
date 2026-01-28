package com.example.weatherbot.handler;

import com.example.weatherbot.service.WeatherService;
import com.kaleert.nyagram.api.methods.updatingmessages.EditMessageText;
import com.kaleert.nyagram.callback.annotation.Callback;
import com.kaleert.nyagram.callback.annotation.CallbackVar;
import com.kaleert.nyagram.command.CommandContext;
import com.kaleert.nyagram.api.objects.replykeyboard.InlineKeyboardMarkup;
import com.kaleert.nyagram.util.keyboard.InlineKeyboardBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class CallbackHandler {

    private final WeatherService weatherService;

    @Callback("weather:refresh:{city}")
    public void onRefresh(CommandContext ctx, @CallbackVar("city") String city) {
        
        String newForecast = weatherService.getWeather(city) + 
                             "\n\n<i>Обновлено: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "</i>";

        InlineKeyboardMarkup keyboard = InlineKeyboardBuilder.create()
                .button("🔄 Обновить", "weather:refresh:" + city)
                .build();

        try {
            ctx.getClient().execute(EditMessageText.builder()
                    .chatId(ctx.getChatId().toString())
                    .messageId(ctx.getMessage().get().getMessageId().intValue())
                    .text(newForecast)
                    .parseMode("HTML")
                    .replyMarkup(keyboard)
                    .build());
        } catch (Exception e) {
            // Игнорируем ошибку "message is not modified"
        }
    }
}
