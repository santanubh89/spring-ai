package com.spring.ai._5functions;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class ToolsConfiguration {

    private final WeatherConfigProperties weatherConfigProperties;

    public ToolsConfiguration(final WeatherConfigProperties weatherConfigProperties) {
        this.weatherConfigProperties = weatherConfigProperties;
    }

    @Bean("weatherFunction")
    @Description("Retrieves the current weather conditions for the given city")
    public Function<WeatherService.Request, WeatherService.Response> weatherFunction() {
        return new WeatherService(weatherConfigProperties);
    }

}
