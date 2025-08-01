package com.example.weatherforecast.model;
import lombok.Data;

@Data
public class ForecastDay {

    private String date;
    private double openWeatherTemp;
    private double weatherApiTemp;
    private int openWeatherHumidity;
    private int weatherApiHumidity;
    private String openWeatherCondition;
    private String weatherApiCondition;
    private double avgTemp;
    private double avgFeelsLike;
    private int avgHumidity;
    private double avgWindSpeed;
    private int avgCloud;

}
