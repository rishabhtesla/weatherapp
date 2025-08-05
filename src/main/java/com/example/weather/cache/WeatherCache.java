package com.example.weather.cache;

import com.example.weather.model.WeatherResponse;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

public class WeatherCache {
    private static final long TTL = 3000;
    private final AtomicReference<WeatherResponse> cache = new AtomicReference<>();
    private volatile long lastUpdated = 0;

    public WeatherResponse get() {
        if ((Instant.now().toEpochMilli() - lastUpdated) < TTL) {
            return cache.get();
        }
        return null;
    }

    public void set(WeatherResponse response) {
        this.cache.set(response);
        this.lastUpdated = Instant.now().toEpochMilli();
    }
}