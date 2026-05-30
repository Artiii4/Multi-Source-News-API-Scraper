package course.api;

import course.ApiClass;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class WeatherApi implements ApiResource {
    private static final String KEY ="84673792a3234c8eb08123353251009";

    private final List<String> urls = new ArrayList<>();

    public WeatherApi() {
        if (KEY == null || KEY.isEmpty()) {
            throw new IllegalArgumentException("WeatherAPI key not found in environment variables");
        }

        String[] cities = {"Moscow", "London", "New York", "Tokyo", "Sydney"};
        for (String city : cities) {
            try {
                String encodedCity = URLEncoder.encode(city, "UTF-8");
                urls.add("http://api.weatherapi.com/v1/current.json?key=" + KEY + "&q=" + encodedCity);
            } catch (Exception e) {
                System.err.println("Encoding error for city: " + city);
            }
        }
    }

    @Override
    public List<String> getUrls() {
        return urls;
    }

    @Override
    public ApiClass getType() {
        return ApiClass.WEATHER;
    }
}