package com.example.weatherforecast.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WeatherData {
    // OpenWeather data
    private double temp;
    private double feelsLike;
    private int humidity;
    private double windSpeed;
    private int cloud;
    private String sunrise;
    private String sunset;
    private String weatherMain;
    private String description;
    private String icon;

    // AQI
    private int aqi;
    private String aqiCategory;

    // Trusted API (WeatherAPI) data
    private double temp2;
    private double feelsLike2;
    private int humidity2;
    private double windSpeed2;
    private int cloud2;

    // Accuracy comparison
    private double tempAccuracy;
    private double feelsLikeAccuracy;
    private double humidityAccuracy;
    private double windSpeedAccuracy;
    private double cloudAccuracy;

    // Overall average accuracy
    private double overallAccuracy;
    private double accuracy;

    private List<ForecastDay> forecastDays;
    private List<ForecastDay> forecastWeatherAPI;
    private List<ForecastDay> forecastOpenWeather;

    private List<String> alerts = new ArrayList<>();

    private String clothingAdvice;




}
