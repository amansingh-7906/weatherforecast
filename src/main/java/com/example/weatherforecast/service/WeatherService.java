package com.example.weatherforecast.service;
import com.example.weatherforecast.model.ForecastDay;
import java.util.*;
import com.example.weatherforecast.model.WeatherData;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.ZoneId;

@Service
public class WeatherService {

    private final String API_KEY = "3e53040211f74e20e050cffd0099f916";
    private final RestTemplate restTemplate = new RestTemplate();


    private String getAqiCategory(int aqi) {
        return switch (aqi) {
            case 1 -> "Good";
            case 2 -> "Fair";
            case 3 -> "Moderate";
            case 4 -> "Poor";
            case 5 -> "Very Poor";
            default -> "Unknown";
        };
    }

    public WeatherData getWeatherData(String city) {
        WeatherData data = new WeatherData();

        data.setForecastOpenWeather(getOpenWeatherForecast(city));
        data.setForecastWeatherAPI(getWeatherApiForecast(city));


        // 1. OpenWeatherMap
        String weatherUrl = String.format(
                "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric",
                city, API_KEY
        );
        String weatherResponse = restTemplate.getForObject(weatherUrl, String.class);
        JSONObject json = new JSONObject(weatherResponse);

        data.setTemp(json.getJSONObject("main").getDouble("temp"));
        data.setFeelsLike(json.getJSONObject("main").getDouble("feels_like"));
        data.setHumidity(json.getJSONObject("main").getInt("humidity"));
        data.setWindSpeed(json.getJSONObject("wind").getDouble("speed"));
        data.setCloud(json.getJSONObject("clouds").getInt("all"));

        JSONArray weatherArr = json.getJSONArray("weather");
        JSONObject weatherObj = weatherArr.getJSONObject(0);
        data.setWeatherMain(weatherObj.getString("main"));
        data.setDescription(weatherObj.getString("description"));
        data.setIcon(weatherObj.getString("icon"));

        long sunrise = json.getJSONObject("sys").getLong("sunrise");
        long sunset = json.getJSONObject("sys").getLong("sunset");
        data.setSunrise(Instant.ofEpochSecond(sunrise).atZone(ZoneId.of("Asia/Kolkata")).toLocalTime().toString());
        data.setSunset(Instant.ofEpochSecond(sunset).atZone(ZoneId.of("Asia/Kolkata")).toLocalTime().toString());

        double lat = json.getJSONObject("coord").getDouble("lat");
        double lon = json.getJSONObject("coord").getDouble("lon");

        // 2. AQI
        String aqiUrl = String.format(
                "https://api.openweathermap.org/data/2.5/air_pollution?lat=%s&lon=%s&appid=%s",
                lat, lon, API_KEY
        );
        String aqiResponse = restTemplate.getForObject(aqiUrl, String.class);
        JSONObject aqiJson = new JSONObject(aqiResponse);

        int aqi = aqiJson.getJSONArray("list").getJSONObject(0).getJSONObject("main").getInt("aqi");
        data.setAqi(aqi);
        data.setAqiCategory(getAqiCategory(aqi));

        // 3. WeatherAPI.com
        String trustedApiUrl = String.format(
                "http://api.weatherapi.com/v1/current.json?key=%s&q=%s",
                "5e325866cd694fab8a125502253007", city
        );
        String trustedResponse = restTemplate.getForObject(trustedApiUrl, String.class);
        JSONObject trustedJson = new JSONObject(trustedResponse);
        JSONObject trustedCurrent = trustedJson.getJSONObject("current");

        double trustedTemp = trustedCurrent.getDouble("temp_c");
        int trustedHumidity = trustedCurrent.getInt("humidity");
        double trustedFeelsLike = trustedCurrent.getDouble("feelslike_c");
        double trustedWind = trustedCurrent.getDouble("wind_kph") / 3.6; // convert km/h to m/s
        int trustedCloud = trustedCurrent.getInt("cloud");

        data.setTemp2(trustedTemp);
        data.setHumidity2(trustedHumidity);

        // 4. Accuracy Calculations
        double tempAcc = 100 - (Math.abs(data.getTemp() - trustedTemp) / data.getTemp() * 100);
        double feelsAcc = 100 - (Math.abs(data.getFeelsLike() - trustedFeelsLike) / data.getFeelsLike() * 100);
        double humAcc = 100 - (Math.abs(data.getHumidity() - trustedHumidity) / (double) data.getHumidity() * 100);
        double windAcc = 100 - (Math.abs(data.getWindSpeed() - trustedWind) / data.getWindSpeed() * 100);
        double cloudAcc = 100 - (Math.abs(data.getCloud() - trustedCloud) / (double) data.getCloud() * 100);

        data.setTempAccuracy(tempAcc);
        data.setHumidityAccuracy(humAcc);

        List<String> alerts = new ArrayList<>();

        if (data.getTemp() > 40) alerts.add("🔥 Heat Alert: Temperature above 40°C");
        if (data.getTemp() < 5) alerts.add("❄️ Cold Alert: Temperature below 5°C");
        if (data.getHumidity() > 85) alerts.add("💧 High Humidity Alert");
        if (data.getWindSpeed() > 10) alerts.add("🌬️ Wind Alert: Strong winds expected");
        if (data.getAqi() >= 4) alerts.add("😷 Poor Air Quality: Avoid outdoor activity");

        data.setAlerts(alerts);

        //clothes
        String clothingAdvice = "";

        if (data.getTemp() >= 35) {
            clothingAdvice = "🩳 Wear light cotton clothes, stay hydrated, and avoid direct sunlight.";
        } else if (data.getTemp() >= 25) {
            clothingAdvice = "👕 Light t-shirt and jeans are good. Don’t forget sunglasses!";
        } else if (data.getTemp() >= 15) {
            clothingAdvice = "🧥 You might need a light jacket, especially in the evening.";
        } else if (data.getTemp() >= 5) {
            clothingAdvice = "🧣 Wear warm clothes and a jacket. It's chilly outside.";
        } else {
            clothingAdvice = "🧤 Bundle up! Heavy winter clothing is recommended.";
        }

        if (data.getHumidity() > 85) {
            clothingAdvice += " 🌂 High humidity — light and breathable clothes preferred.";
        }

        if (data.getWeatherMain().toLowerCase().contains("rain")) {
            clothingAdvice += " ☔ Carry an umbrella or raincoat.";
        }

        data.setClothingAdvice(clothingAdvice);



        // 5. Overall Accuracy (Average of all)
        double overall = (tempAcc + feelsAcc + humAcc + windAcc + cloudAcc) / 5;
        data.setAccuracy(overall);

        return data;


    }
    private List<ForecastDay> getOpenWeatherForecast(String city) {
        String url = String.format(
                "https://api.openweathermap.org/data/2.5/forecast?q=%s&appid=%s&units=metric",
                city, API_KEY
        );
        String response = restTemplate.getForObject(url, String.class);
        JSONObject json = new JSONObject(response);
        JSONArray list = json.getJSONArray("list");

        Map<String, List<JSONObject>> groupedByDay = new LinkedHashMap<>();

        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.getJSONObject(i);
            String dateTime = item.getString("dt_txt");
            String date = dateTime.split(" ")[0]; // get YYYY-MM-DD
            groupedByDay.putIfAbsent(date, new ArrayList<>());
            groupedByDay.get(date).add(item);
        }

        List<ForecastDay> forecast = new ArrayList<>();

        for (Map.Entry<String, List<JSONObject>> entry : groupedByDay.entrySet()) {
            String date = entry.getKey();
            List<JSONObject> dayData = entry.getValue();

            double sumTemp = 0, sumFeels = 0, sumWind = 0;
            int sumHumidity = 0, sumCloud = 0;

            for (JSONObject obj : dayData) {
                JSONObject main = obj.getJSONObject("main");
                sumTemp += main.getDouble("temp");
                sumFeels += main.getDouble("feels_like");
                sumHumidity += main.getInt("humidity");

                sumWind += obj.getJSONObject("wind").getDouble("speed");
                sumCloud += obj.getJSONObject("clouds").getInt("all");
            }

            int count = dayData.size();
            ForecastDay fd = new ForecastDay();
            fd.setDate(date);
            fd.setAvgTemp(sumTemp / count);
            fd.setAvgFeelsLike(sumFeels / count);
            fd.setAvgHumidity(sumHumidity / count);
            fd.setAvgWindSpeed(sumWind / count);
            fd.setAvgCloud(sumCloud / count);

            forecast.add(fd);
        }

        return forecast;

    }
    private List<ForecastDay> getWeatherApiForecast(String city) {
        String url = String.format(
                "http://api.weatherapi.com/v1/forecast.json?key=%s&q=%s&days=5",
                "5e325866cd694fab8a125502253007", city
        );

        String response = restTemplate.getForObject(url, String.class);
        JSONObject json = new JSONObject(response);
        JSONArray forecastArray = json.getJSONObject("forecast").getJSONArray("forecastday");

        List<ForecastDay> forecast = new ArrayList<>();

        for (int i = 0; i < forecastArray.length(); i++) {
            JSONObject dayObj = forecastArray.getJSONObject(i);
            JSONObject day = dayObj.getJSONObject("day");

            ForecastDay fd = new ForecastDay();
            fd.setDate(dayObj.getString("date"));
            fd.setAvgTemp(day.getDouble("avgtemp_c"));
            fd.setAvgFeelsLike(day.getDouble("avgtemp_c")); // ✅ FeelsLike ~ AvgTemp approx

            fd.setAvgHumidity(day.getInt("avghumidity"));
            fd.setAvgWindSpeed(day.getDouble("maxwind_kph") / 3.6); // km/h to m/s
            fd.setAvgCloud(day.optInt("daily_chance_of_rain", 0)); // or 0 if not present

            forecast.add(fd);
        }

        return forecast;
    }

}
