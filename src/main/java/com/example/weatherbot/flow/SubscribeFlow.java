package com.example.weatherbot.flow;

import com.example.weatherbot.entity.Subscription;
import com.example.weatherbot.repository.SubscriptionRepository;
import com.kaleert.nyagram.command.BotCommand;
import com.kaleert.nyagram.command.CommandContext;
import com.kaleert.nyagram.command.CommandHandler;
import com.kaleert.nyagram.fsm.SessionManager;
import com.kaleert.nyagram.fsm.UserSession;
import com.kaleert.nyagram.fsm.annotation.SessionData;
import com.kaleert.nyagram.fsm.annotation.StateAction;
import com.kaleert.nyagram.validation.Validation; // <-- Import
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@BotCommand(description = "Настроить рассылку")
@RequiredArgsConstructor
public class SubscribeFlow {

    private final SessionManager sessionManager;
    private final SubscriptionRepository repository;

    public static final String WAITING_CITY = "SUB:WAIT_CITY";
    public static final String WAITING_TIME = "SUB:WAIT_TIME";

    @CommandHandler(value = "/subscribe", aliases = {"📝 Подписаться"})
    public void start(CommandContext ctx) {
        sessionManager.startSession(ctx.getUserId(), ctx.getChatId(), WAITING_CITY);
        ctx.reply("📝 Настройка рассылки.\nВведите название <b>города</b>:", "HTML");
    }

    @StateAction(WAITING_CITY)
    public void onCityInput(CommandContext ctx, UserSession session) {
        String city = ctx.getText();
        session.putData("city", city);
        sessionManager.updateState(ctx.getUserId(), WAITING_TIME);
        
        ctx.reply("Город: <b>" + city + "</b>.\nТеперь введите время (формат HH:mm):");
    }

    // Используем встроенную валидацию Nyagram
    @StateAction(value = WAITING_TIME, clearAfter = true) 
    public void onTimeInput(
            CommandContext ctx, 
            @SessionData("city") String city,
            // Regex проверка формата времени (00:00 - 23:59)
            @Validation(pattern = "^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$") String time
    ) {
        Subscription sub = new Subscription(ctx.getChatId(), city, time);
        repository.save(sub);

        ctx.reply("✅ Подписка оформлена! Ждите прогноз в " + time);
    }
}