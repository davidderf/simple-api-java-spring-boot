package com.example.weatherapi.handler;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Plain unit test: no Spring context needed because the handler is a plain class. */
class GetWeatherForecastHandlerTests {

    private final GetWeatherForecastHandler handler = new GetWeatherForecastHandler();

    @Test
    void returnsOneForecastPerDayStartingTomorrow() {
        var forecasts = handler.handle(5);

        assertThat(forecasts).hasSize(5);
        assertThat(forecasts.getFirst().date()).isEqualTo(LocalDate.now().plusDays(1));
        assertThat(forecasts).allSatisfy(f -> {
            assertThat(f.temperatureC()).isBetween(-20, 54);
            assertThat(f.summary()).isNotBlank();
        });
    }
}
