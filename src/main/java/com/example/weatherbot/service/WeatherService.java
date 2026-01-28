package com.example.weatherbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import com.kaleert.nyagram.util.TextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    @Value("${weather.api-key}")
    private String apiKey;
    
    private final RestTemplate restTemplate = new RestTemplate();

    public String getWeather(String city) {
        String url = String.format(
            "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric&lang=ru",
            city, apiKey
        );

        try {
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);
            
            if (response == null) return "Ошибка получения данных.";

            String desc = response.path("weather").get(0).path("description").asText();
            double temp = response.path("main").path("temp").asDouble();
            double feelsLike = response.path("main").path("feels_like").asDouble();
            int humidity = response.path("main").path("humidity").asInt();
            double wind = response.path("wind").path("speed").asDouble();
            
            return String.format(
                "🌤 <b>Погода в %s</b>:\n\n" +
                "%s\n" +
                "🌡 Температура: <b>%.1f°C</b> (ощущается как %.1f°C)\n" +
                "💧 Влажность: %d%%\n" +
                "💨 Ветер: %.1f м/с",
                TextUtil.escapeHtml(city), desc.substring(0, 1).toUpperCase() + desc.substring(1), temp, feelsLike, humidity, wind
            );
        } catch (Exception e) {
            log.error("Error fetching weather for city: {}", city, e);
            return "❌ Не удалось найти город <b>" + city + "</b>. Проверьте название.";
        }
    }
}
