package com.example.weather.client;

import com.example.weather.model.WeatherResponse;

public interface WeatherProvider {
    WeatherResponse fetch();
}
