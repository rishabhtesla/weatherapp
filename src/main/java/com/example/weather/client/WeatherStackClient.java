package com.example.weather.client;

import com.example.weather.model.WeatherResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

@Component
public class WeatherStackClient implements WeatherProvider {

    private static final String API_KEY = "YOUR_WEATHERSTACK_KEY";
    private static final String URL = "http://api.weatherstack.com/current?access_key=%s&query=Melbourne";

    @Override
    public WeatherResponse fetch() {
        RestTemplate restTemplate = new RestTemplate();
        String response = restTemplate.getForObject(String.format(URL, API_KEY), String.class);
        JSONObject json = new JSONObject(response);
        if (!json.has("current")) throw new RuntimeException("Invalid WeatherStack response");

        double temp = json.getJSONObject("current").getDouble("temperature");
        double wind = json.getJSONObject("current").getDouble("wind_speed");
        return new WeatherResponse(temp, wind);
    }
}
