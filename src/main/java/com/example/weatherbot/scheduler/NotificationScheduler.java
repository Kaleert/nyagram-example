package com.example.weatherbot.scheduler;

import com.example.weatherbot.entity.Subscription;
import com.example.weatherbot.repository.SubscriptionRepository;
import com.example.weatherbot.service.WeatherService;
import com.kaleert.nyagram.client.NyagramClient;
import com.kaleert.nyagram.api.methods.send.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private final SubscriptionRepository repository;
    private final WeatherService weatherService;
    private final NyagramClient botClient;

    @Scheduled(cron = "0 * * * * *") // Запуск каждую минуту в 00 секунд
    public void sendNotifications() {
        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        
        List<Subscription> subs = repository.findAllByNotificationTime(currentTime);

        if (!subs.isEmpty()) {
            log.info("Рассылка: найдено {} подписок для времени {}", subs.size(), currentTime);
        }

        for (Subscription sub : subs) {
            // Чтобы не блокировать поток планировщика, выполняем отправку асинхронно
            // (можно использовать @Async, но NyagramClient уже имеет executeAsync)
            try {
                String forecast = weatherService.getWeather(sub.getCity());
                
                botClient.executeAsync(SendMessage.builder()
                        .chatId(sub.getChatId().toString())
                        .text("⏰ <b>Ежедневный прогноз:</b>\n" + forecast)
                        .parseMode("HTML")
                        .build());
                        
            } catch (Exception e) {
                log.error("Ошибка отправки пользователю {}", sub.getChatId(), e);
            }
        }
    }
}
