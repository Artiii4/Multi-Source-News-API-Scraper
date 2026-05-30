package course;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class DataSaverJSONTest {

    @Test
    void testSaveDataCurrency(@TempDir Path tempDir) throws IOException {
        Path outputPath = tempDir.resolve("output.json");
        DataSaverJSON saver = new DataSaverJSON(outputPath.toString());
        CurrencyRates rates = new CurrencyRates();
        rates.setDate("2023-01-01");
        rates.setRates(Map.of("EUR", 0.85, "GBP", 0.75, "JPY", 110.0, "CNY", 6.5));

        saver.saveData(rates, ApiClass.CURRENCY);

        assertTrue(Files.exists(outputPath));
        String content = Files.readString(outputPath);
        System.out.println("Currency JSON content: " + content); // Дебаг
        assertTrue(content.contains("\"date\": \"2023-01-01\""), "Date not found in JSON");
        assertTrue(content.contains("\"EUR\": 0.85"), "EUR rate not found in JSON");
    }

    @Test
    void testSaveDataWeather(@TempDir Path tempDir) throws IOException {
        Path outputPath = tempDir.resolve("output.json");
        DataSaverJSON saver = new DataSaverJSON(outputPath.toString());
        WeatherData weatherData = new WeatherData();

        WeatherData.Location location = new WeatherData.Location();
        location.setName("Moscow");
        weatherData.setLocation(location);

        WeatherData.WeatherCurrent current = new WeatherData.WeatherCurrent();
        current.setTempC(20.0);
        current.setWindKph(10.0);
        current.setHumidity(50);
        current.setLastUpdated("2023-01-01 12:00");

        WeatherData.WeatherCurrent.Condition condition = new WeatherData.WeatherCurrent.Condition();
        condition.setText("Sunny");
        current.setCondition(condition);

        weatherData.setCurrent(current);

        saver.saveData(weatherData, ApiClass.WEATHER);

        assertTrue(Files.exists(outputPath));
        String content = Files.readString(outputPath);
        System.out.println("Weather JSON content: " + content); // Дебаг
        assertTrue(content.contains("\"name\": \"Moscow\""), "Location name not found");
        assertTrue(content.contains("\"tempC\": 20.0"), "Temperature not found");
    }

    @Test
    void testSaveDataNews(@TempDir Path tempDir) throws IOException {
        Path outputPath = tempDir.resolve("output.json");
        DataSaverJSON saver = new DataSaverJSON(outputPath.toString());
        NewsResponse newsResponse = new NewsResponse();
        newsResponse.setStatus("ok");
        newsResponse.setTotalResults(1);

        NewsResponse.Article article = new NewsResponse.Article();
        article.setTitle("Test News");
        article.setAuthor("Test Author");
        article.setPublishedAt("2023-01-01");

        NewsResponse.Source source = new NewsResponse.Source();
        source.setName("Test Source");
        article.setSource(source);

        newsResponse.setArticles(java.util.List.of(article));

        saver.saveData(newsResponse, ApiClass.NEWS);

        assertTrue(Files.exists(outputPath));
        String content = Files.readString(outputPath);
        System.out.println("News JSON content: " + content);
        assertTrue(content.contains("\"title\": \"Test News\""), "Title not found");
        assertTrue(content.contains("\"author\": \"Test Author\""), "Author not found");
    }
}