package com.example.weatherapi.controller;

import com.example.weatherapi.handler.GetWeatherForecastHandler;
import com.example.weatherapi.model.WeatherForecast;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Thin HTTP layer: maps the route and hands off to the handler.
 * No business logic lives here.
 *
 * {@code @RestController} = {@code @Controller} + {@code @ResponseBody}, so the
 * return value is written to the response as JSON.
 */
@RestController
@RequestMapping("/weatherforecast")
public class WeatherForecastController {

    private static final int FORECAST_DAYS = 5;

    private final GetWeatherForecastHandler handler;

    // Constructor injection: Spring supplies the handler bean automatically.
    public WeatherForecastController(GetWeatherForecastHandler handler) {
        this.handler = handler;
    }

    @GetMapping
    public List<WeatherForecast> get() {
        return handler.handle(FORECAST_DAYS);
    }
}
