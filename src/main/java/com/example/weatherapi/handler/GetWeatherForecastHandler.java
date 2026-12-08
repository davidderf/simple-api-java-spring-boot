package com.example.weatherapi.handler;

import com.example.weatherapi.model.WeatherForecast;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

/**
 * Holds the logic for "get the weather forecast". The controller only
 * delegates here, so this class can be tested without any HTTP plumbing
 * and swapped for a real data source later.
 *
 * {@code @Component} registers it as a Spring bean so it can be injected.
 */
@Component
public class GetWeatherForecastHandler {

    private static final List<String> SUMMARIES = List.of(
            "Freezing", "Bracing", "Chilly", "Cool", "Mild",
            "Warm", "Balmy", "Hot", "Sweltering", "Scorching");

    public List<WeatherForecast> handle(int days) {
        var random = ThreadLocalRandom.current();
        var today = LocalDate.now();

        return IntStream.rangeClosed(1, days)
                .mapToObj(i -> new WeatherForecast(
                        today.plusDays(i),
                        random.nextInt(-20, 55),
                        SUMMARIES.get(random.nextInt(SUMMARIES.size()))))
                .toList();
    }
}
