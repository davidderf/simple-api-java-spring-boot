package com.example.weatherapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

/**
 * The data returned by the API. A record is an immutable data carrier:
 * Java generates the constructor, accessors, equals/hashCode and toString.
 * Jackson serializes each record component as a JSON property.
 */
public record WeatherForecast(LocalDate date, int temperatureC, String summary) {

    /**
     * Derived value. Jackson only serializes record components by default,
     * so {@code @JsonProperty} is needed to include it in the JSON.
     */
    @JsonProperty
    public int temperatureF() {
        return 32 + (int) (temperatureC / 0.5556);
    }
}
