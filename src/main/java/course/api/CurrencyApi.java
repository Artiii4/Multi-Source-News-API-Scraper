package course.api;

import course.ApiClass;

import java.util.ArrayList;
import java.util.List;

public class CurrencyApi implements ApiResource {
    private final List<String> urls = new ArrayList<>();

    public CurrencyApi() {
        urls.add("https://api.exchangerate-api.com/v4/latest/USD");
        urls.add("https://open.er-api.com/v6/latest/USD");
    }

    @Override
    public List<String> getUrls() {
        return urls;
    }

    @Override
    public ApiClass getType() {
        return ApiClass.CURRENCY;
    }
}