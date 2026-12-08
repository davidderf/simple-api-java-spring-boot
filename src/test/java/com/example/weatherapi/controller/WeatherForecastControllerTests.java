package com.example.weatherapi.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.weatherapi.handler.GetWeatherForecastHandler;
import com.example.weatherapi.model.WeatherForecast;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web-layer slice test: starts only the MVC parts for this controller and
 * replaces the handler with a mock, so we test routing + JSON shape only.
 */
@WebMvcTest(WeatherForecastController.class)
class WeatherForecastControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetWeatherForecastHandler handler;

    @Test
    void getReturnsForecastsFromHandlerAsJson() throws Exception {
        when(handler.handle(5)).thenReturn(List.of(
                new WeatherForecast(LocalDate.of(2026, 1, 1), 20, "Mild")));

        mockMvc.perform(get("/weatherforecast"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value("2026-01-01"))
                .andExpect(jsonPath("$[0].temperatureC").value(20))
                .andExpect(jsonPath("$[0].temperatureF").value(67))
                .andExpect(jsonPath("$[0].summary").value("Mild"));
    }
}
