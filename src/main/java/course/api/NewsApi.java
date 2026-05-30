package course.api;

import course.ApiClass;

import java.util.ArrayList;
import java.util.List;

public class NewsApi implements ApiResource {
    private static final String KEY = "e63e92e5878343ccbc22164ea29022d0";

    private final List<String> urls = new ArrayList<>();

    public NewsApi() {
        urls.add("https://newsapi.org/v2/top-headlines?country=us&apiKey=" + KEY);
        urls.add("https://newsapi.org/v2/top-headlines?category=technology&apiKey=" + KEY);
        urls.add("https://newsapi.org/v2/top-headlines?country=ru&apiKey=" + KEY);
    }

    @Override
    public List<String> getUrls() {
        return urls;
    }

    @Override
    public ApiClass getType() {
        return ApiClass.NEWS;
    }
}