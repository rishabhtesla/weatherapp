package com.example.weather.model;

public class WeatherResponse {
    private double temperature_degrees;
    private double wind_speed;

    public WeatherResponse(double temp, double wind) {
        this.temperature_degrees = temp;
        this.wind_speed = wind;
    }

    public double getTemperature_degrees() {
        return temperature_degrees;
    }

    public double getWind_speed() {
        return wind_speed;
    }
}