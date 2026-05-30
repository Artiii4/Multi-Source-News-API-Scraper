package course;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherDataTest {

    @Test
    void testWeatherDataLocationGettersAndSetters() {
        WeatherData.Location location = new WeatherData.Location();

        location.setName("Moscow");
        location.setRegion("Moscow Oblast");
        location.setCountry("Russia");
        location.setLat(55.7558);
        location.setLon(37.6173);
        location.setTzId("Europe/Moscow");
        location.setLocaltimeEpoch(1640995200L);
        location.setLocaltime("2022-01-01 0:00");

        assertEquals("Moscow", location.getName());
        assertEquals("Moscow Oblast", location.getRegion());
        assertEquals("Russia", location.getCountry());
        assertEquals(55.7558, location.getLat(), 0.0001);
        assertEquals(37.6173, location.getLon(), 0.0001);
        assertEquals("Europe/Moscow", location.getTzId());
        assertEquals(1640995200L, location.getLocaltimeEpoch());
        assertEquals("2022-01-01 0:00", location.getLocaltime());
    }

    @Test
    void testWeatherDataCurrentGettersAndSetters() {
        WeatherData.WeatherCurrent current = new WeatherData.WeatherCurrent();
        WeatherData.WeatherCurrent.Condition condition = new WeatherData.WeatherCurrent.Condition();

        condition.setText("Sunny");
        current.setTempC(25.5);
        current.setCondition(condition);
        current.setWindKph(15.3);
        current.setHumidity(65);
        current.setLastUpdated("2022-01-01 12:00");
        current.setLastUpdatedEpoch(1641038400L);

        assertEquals(25.5, current.getTempC(), 0.01);
        assertEquals("Sunny", current.getCondition().getText());
        assertEquals(15.3, current.getWindKph(), 0.01);
        assertEquals(65, current.getHumidity());
        assertEquals("2022-01-01 12:00", current.getLastUpdated());
        assertEquals(1641038400L, current.getLastUpdatedEpoch());
    }

    @Test
    void testWeatherDataFullStructure() {
        WeatherData weatherData = new WeatherData();
        WeatherData.Location location = new WeatherData.Location();
        WeatherData.WeatherCurrent current = new WeatherData.WeatherCurrent();
        WeatherData.WeatherCurrent.Condition condition = new WeatherData.WeatherCurrent.Condition();

        condition.setText("Cloudy");

        location.setName("London");
        location.setCountry("UK");

        current.setTempC(18.5);
        current.setCondition(condition);
        current.setHumidity(75);

        weatherData.setLocation(location);
        weatherData.setCurrent(current);

        assertEquals("London", weatherData.getLocation().getName());
        assertEquals("UK", weatherData.getLocation().getCountry());
        assertEquals(18.5, weatherData.getCurrent().getTempC(), 0.01);
        assertEquals("Cloudy", weatherData.getCurrent().getCondition().getText());
        assertEquals(75, weatherData.getCurrent().getHumidity());
    }

    @Test
    void testSaveDataWeather() throws IOException {
        DataSaverAlternativeCSV saver = new DataSaverAlternativeCSV();
        WeatherData weather = new WeatherData();
        WeatherData.Location loc = new WeatherData.Location();
        loc.setName("TestCity");
        weather.setLocation(loc);
        WeatherData.WeatherCurrent cur = new WeatherData.WeatherCurrent();
        cur.setTempC(15.5);
        cur.setWindKph(5.0);
        cur.setHumidity(80);
        cur.setLastUpdated("2025-01-01 10:00");
        WeatherData.WeatherCurrent.Condition cond = new WeatherData.WeatherCurrent.Condition();
        cond.setText("Rainy");
        cur.setCondition(cond);
        weather.setCurrent(cur);
        saver.saveData(weather, ApiClass.WEATHER);

        String content = Files.readString(Paths.get("data.csv"));
        assertTrue(content.contains("tempC,condition"), "должен быть заголовок погоды");
        assertTrue(content.contains("15.5"), "должна быть записана температура");
        assertTrue(content.contains("Rainy"), "должно быть записано условие");
    }

}