package course;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import course.api.ApiResource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiFetcher {
    private final ExecutorService executor;
    private final long timeoutMs;
    private final List<ApiResource> apiResources;
    private final HttpClient httpClient;
    private final DataSaver dataSaver;

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ApiFetcher(int threadCount, long timeoutSeconds, List<ApiResource> apiResources, DataSaver dataSaver) {
        this.executor = Executors.newFixedThreadPool(threadCount);
        this.timeoutMs = timeoutSeconds * 1000;
        this.dataSaver = dataSaver;
        this.apiResources = apiResources;
        this.httpClient = HttpClient.newHttpClient();
    }

    public void startFetching() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));

        for (ApiResource apiResource : apiResources) {
            executor.submit(() -> processApi(apiResource));
        }
    }

    public void processApi(ApiResource apiResource) {
        while (!Thread.currentThread().isInterrupted()) {
            for (String url : apiResource.getUrls()) {
                try {
                    String jsonResponse = fetchData(url);
                    if (jsonResponse != null) {
                        try {
                            Object dataObject = objectMapper.readValue(jsonResponse, apiResource.getType().getResponseType());
                            printData(dataObject, apiResource.getType());
                            saveData(dataObject, apiResource.getType());
                            Thread.sleep(500);
                        } catch (Exception e) {
                            System.err.println("Error parsing JSON from " + url + ": " + e.getMessage());
                        }
                    }
                    Thread.sleep(2000);
                } catch (Exception e) {
                    System.err.println("Error processing " + url + ": " + e.getMessage());
                }
            }
            try {
                Thread.sleep(timeoutMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    void printData(Object data, ApiClass apiClass) {
        if (data instanceof CurrencyRates) {
            CurrencyRates rates = (CurrencyRates) data;
            String date = rates.getDate() != null ? rates.getDate() : "N/A";
            System.out.println("Currency data: " + date +
                    " | EUR: " + rates.getRates().getOrDefault("EUR", 0.0) +
                    " | GBP: " + rates.getRates().getOrDefault("GBP", 0.0) +
                    " | JPY: " + rates.getRates().getOrDefault("JPY", 0.0) +
                    " | CNY: " + rates.getRates().getOrDefault("CNY", 0.0));
        } else if (data instanceof WeatherData) {
            WeatherData weather = (WeatherData) data;
            WeatherData.WeatherCurrent current = weather.getCurrent();
            System.out.println("Weather data: " + weather.getLocation().getName() +
                    " | " + current.getTempC() + "°C" +
                    " | " + current.getCondition().getText() +
                    " | Wind: " + current.getWindKph() + "km/h" +
                    " | Humidity: " + current.getHumidity() + "%");
        } else if (data instanceof NewsResponse) {
            NewsResponse news = (NewsResponse) data;
            for (NewsResponse.Article article : news.getArticles()) {
                String publishedAt = article.getPublishedAt() != null ? article.getPublishedAt() : "N/A";
                String title = article.getTitle() != null ? article.getTitle() : "N/A";
                String author = article.getAuthor() != null ? article.getAuthor() : "N/A";
                String source = article.getSource() != null ? article.getSource().getName() : "N/A";
                String url = article.getUrl() != null ? article.getUrl() : "N/A";
                System.out.println("News: " + publishedAt + " | " + title + " | " + author + " | " + source + " | " + url);
            }
        }
    }

    String fetchData(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            } else {
                System.err.println("HTTP error for " + url + ": code " + response.statusCode());
                return null;
            }
        } catch (IOException | InterruptedException  e) {
            System.err.println("Error fetching " + url + ": " + e.getClass().getSimpleName() + " - " + e.getMessage());
            return null;
        }
    }

    private synchronized void saveData(Object data, ApiClass apiClass){
        try {
            dataSaver.saveData(data, apiClass);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void shutdown() {
        System.out.println("Shutting down API fetcher...");
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
}