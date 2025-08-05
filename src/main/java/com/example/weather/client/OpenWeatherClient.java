package com.example.weather.client;

import com.example.weather.model.WeatherResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

@Component
public class OpenWeatherClient implements WeatherProvider {

    private static final String API_KEY = "YOUR_OPENWEATHER_KEY";

    private static final String URL = "http://api.openweathermap.org/data/2.5/weather?q=melbourne,AU&appid=%s&units=metric";

    @Override
    public WeatherResponse fetch() {
        RestTemplate restTemplate = new RestTemplate();
        String response = restTemplate.getForObject(String.format(URL, API_KEY), String.class);
        JSONObject json = new JSONObject(response);
        if (!json.has("main")) throw new RuntimeException("Invalid OpenWeather response");

        double temp = json.getJSONObject("main").getDouble("temp");
        double wind = json.getJSONObject("wind").getDouble("speed");
        return new WeatherResponse(temp, wind);
    }
}
