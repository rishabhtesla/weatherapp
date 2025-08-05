package com.example.weather.service;

import com.example.weather.client.WeatherProvider;
import com.example.weather.model.WeatherResponse;
import com.example.weather.cache.WeatherCache;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WeatherService {

    private final List<WeatherProvider> providers;
    private final WeatherCache cache = new WeatherCache();

    public WeatherService(List<WeatherProvider> providers) {
        this.providers = providers;
    }

    public WeatherResponse getWeather() {
        WeatherResponse cached = cache.get();
        if (cached != null) return cached;

        for (WeatherProvider provider : providers) {
            try {
                WeatherResponse result = provider.fetch();
                if (result != null) {
                    cache.set(result);
                    return result;
                }
            } catch (Exception ignored) {
                // Try next provider
            }
        }

        if (cached != null) return cached;

        throw new RuntimeException("All weather providers failed");
    }
}
