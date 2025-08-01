package com.example.weatherforecast.controller;

import com.example.weatherforecast.model.WeatherData;
import com.example.weatherforecast.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    // WeatherController.java
    @GetMapping("/weather")
    public String getWeather(@RequestParam(required = false) String city, Model model) {
        if (city != null && !city.isEmpty()) {
            WeatherData data = weatherService.getWeatherData(city);
            model.addAttribute("weatherData", data);
            model.addAttribute("cityName", city);
        }
        return "weather";
    }
    @GetMapping("/")
    public String home() {
        return "weather"; // same page for both form and results
    }


}
