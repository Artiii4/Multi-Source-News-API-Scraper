package course;

import course.api.NewsApi;
import course.api.WeatherApi;
import course.api.ApiResource;
import course.api.CurrencyApi;

public enum ApiClass {
    CURRENCY("CURRENCY", new CurrencyApi(), CurrencyRates.class),
    NEWS("NEWS", new NewsApi(), NewsResponse.class),
    WEATHER("WEATHER", new WeatherApi(), WeatherData.class);

    private final String type;
    private final ApiResource apiResource;
    private final Class<?> responseType;

    ApiClass(String type, ApiResource apiResource, Class<?> responseType) {
        this.type = type;
        this.apiResource = apiResource;
        this.responseType = responseType;
    }

    public String getType() { return type; }
    public ApiResource getApiResource() { return apiResource; }
    public Class<?> getResponseType() { return responseType; }
    public String getName() { return type; }
}