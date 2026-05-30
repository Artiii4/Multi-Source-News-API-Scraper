package course;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

public class DataSaverAlternativeCSVMultiSectionTest {

    @TempDir
    Path tempDir;

    private void withUserDir(Path dir, Runnable r) {
        String orig = System.getProperty("user.dir");
        System.setProperty("user.dir", dir.toAbsolutePath().toString());
        try { r.run(); } finally { System.setProperty("user.dir", orig); }
    }

    private Path findCsvFileCreatedAfter(long sinceMillis) throws IOException {
        Path[] bases = new Path[] {
                tempDir,
                Paths.get(System.getProperty("user.dir")),
                Paths.get(System.getProperty("java.io.tmpdir")),
                Paths.get(System.getProperty("user.home")),
                Paths.get("target").toAbsolutePath()
        };

        for (Path base : bases) {
            if (base == null || !Files.exists(base)) continue;
            try (Stream<Path> s = Files.walk(base, 4)) {
                Path p = s.filter(Files::isRegularFile)
                        .filter(x -> x.getFileName().toString().toLowerCase().endsWith(".csv"))
                        .filter(x -> {
                            try { return Files.getLastModifiedTime(x).toMillis() >= sinceMillis; }
                            catch (IOException e) { return false; }
                        })
                        .findFirst().orElse(null);
                if (p != null) return p;
            } catch (Exception ignored) {}
        }
        return null;
    }

    /* Small helper to set fields or call setters (similar to previous helper) */
    private static void setProperty(Object target, String[] candidateNames, Object value) {
        if (target == null) throw new IllegalArgumentException("target == null");
        Class<?> cls = target.getClass();

        for (String baseName : candidateNames) {
            if (baseName == null) continue;
            String setter = "set" + (baseName.length() > 0 ? Character.toUpperCase(baseName.charAt(0)) + baseName.substring(1) : baseName);
            for (java.lang.reflect.Method m : cls.getMethods()) {
                if (m.getName().equals(setter) && m.getParameterCount() == 1) {
                    try { m.invoke(target, value); return; } catch (Exception ignored) {}
                }
            }
        }

        for (String name : candidateNames) {
            if (name == null) continue;
            String[] tryNames = new String[] { name, "_" + name, name.toLowerCase() };
            for (String fn : tryNames) {
                try {
                    Field f = cls.getDeclaredField(fn);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException | IllegalAccessException ignored) {}
            }
        }

        if (value != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (f.getType().isAssignableFrom(value.getClass())) {
                    try { f.setAccessible(true); f.set(target, value); return; } catch (IllegalAccessException ignored) {}
                }
            }
        }

        throw new RuntimeException("Не удалось установить свойство " + String.join(",", candidateNames) + " в " + cls.getName());
    }

    @Test
    void saveCurrencyThenWeatherThenNewsCreatesAllSections() throws Exception {
        DataSaverAlternativeCSV saver = new DataSaverAlternativeCSV();

        // CurrencyRates with rates
        CurrencyRates cr = new CurrencyRates();
        try { cr.getClass().getMethod("setBase", String.class).invoke(cr, "USD"); } catch (Exception ignored) {}
        setProperty(cr, new String[] { "rates", "exchangeRates", "map" }, Map.of("EUR", 0.9));

        // WeatherData: ensure location and current.condition.text are set to avoid NPE
        WeatherData w = new WeatherData();
        WeatherData.Location loc = new WeatherData.Location();
        try { loc.getClass().getMethod("setName", String.class).invoke(loc, "LocA"); } catch (Exception ignored) {}
        setProperty(w, new String[] { "location" }, loc);

        WeatherData.WeatherCurrent cur = new WeatherData.WeatherCurrent();
        try { cur.getClass().getMethod("setTempC", double.class).invoke(cur, 9.9); } catch (Exception ignored) {}
        WeatherData.WeatherCurrent.Condition cond = new WeatherData.WeatherCurrent.Condition();
        try { cond.getClass().getMethod("setText", String.class).invoke(cond, "Snowy"); } catch (Exception ignored) {}
        setProperty(cur, new String[] { "condition" }, cond);
        setProperty(w, new String[] { "current" }, cur);

        // News
        NewsResponse news = new NewsResponse();
        NewsResponse.Article a = new NewsResponse.Article();
        try { a.getClass().getMethod("setTitle", String.class).invoke(a, "Hello"); } catch (Exception ignored) {}
        setProperty(news, new String[] { "articles" }, List.of(a));

        long t0 = System.currentTimeMillis();
        withUserDir(tempDir, () -> {
            saver.saveData(cr, ApiClass.CURRENCY);
            saver.saveData(w, ApiClass.WEATHER);
            saver.saveData(news, ApiClass.NEWS);
        });

        Path out = findCsvFileCreatedAfter(t0);
        assertNotNull(out, "No CSV file created; check where DataSaverAlternativeCSV writes files");
        String content = Files.readString(out);

        assertTrue(content.contains("USD") || content.toUpperCase().contains("CURRENCY") || content.contains("base"),
                "CSV must contain currency data or header");
        assertTrue(content.contains("LocA") || content.contains("tempC") || content.toLowerCase().contains("weather"),
                "CSV must contain weather data or header");
        assertTrue(content.contains("Hello") || content.contains("publishedAt") || content.toLowerCase().contains("news"),
                "CSV must contain news data or header");
    }
}
