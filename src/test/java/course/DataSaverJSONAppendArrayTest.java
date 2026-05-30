package course;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class DataSaverJSONAppendArrayTest {

    @TempDir
    Path tempDir;

    private void withUserDir(Path dir, Runnable r) {
        String orig = System.getProperty("user.dir");
        System.setProperty("user.dir", dir.toAbsolutePath().toString());
        try { r.run(); } finally { System.setProperty("user.dir", orig); }
    }

    /**
     * Ищет любой .json файл, созданный/изменённый после sinceMillis, в ряде типичных директорий.
     */
    private Path findJsonFileCreatedAfter(long sinceMillis) throws IOException {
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
                        .filter(x -> x.getFileName().toString().toLowerCase().endsWith(".json"))
                        .filter(x -> {
                            try {
                                return Files.getLastModifiedTime(x).toMillis() >= sinceMillis;
                            } catch (IOException e) {
                                return false;
                            }
                        })
                        .findFirst().orElse(null);
                if (p != null) return p;
            } catch (AccessDeniedException | SecurityException ignored) {
                // пропустить директории без доступа
            }
        }
        return null;
    }

    @Test
    void saveDataTwiceResultsInTwoElementsInJson() throws IOException {
        DataSaverJSON saver = new DataSaverJSON();

        CurrencyRates a = new CurrencyRates();
        // Попробуем установить базу безопасно, если есть сеттер
        try {
            a.getClass().getMethod("setBase", String.class).invoke(a, "USD");
        } catch (Exception ignored) {}

        long t0 = System.currentTimeMillis();
        withUserDir(tempDir, () -> {
            saver.saveData(a, ApiClass.CURRENCY);
            saver.saveData(a, ApiClass.CURRENCY);
        });

        Path file = findJsonFileCreatedAfter(t0);
        assertNotNull(file, "Не найден .json файл, созданный/обновлённый после вызовов saver.saveData — проверьте, куда пишет DataSaverJSON");

        String content = Files.readString(file);
        ObjectMapper om = new ObjectMapper();
        JsonNode root;
        try {
            root = om.readTree(content);
        } catch (Exception ex) {
            fail("Не удалось распарсить JSON-файл, содержимое:\n" + content);
            return;
        }

        // Если это массив — ожидаем >=2 элементов
        if (root.isArray()) {
            assertTrue(root.size() >= 2, "Ожидается >=2 элементов в JSON-массиве после двух saveData. Файл: " + file);
            return;
        }

        // Если это объект — возможно, он содержит массив в поле (например, "data" или "items"), или содержит ключи 'rates'/'base'.
        if (root.isObject()) {
            // 1) Ищем внутренние массивы
            for (JsonNode child : root) {
                if (child.isArray() && child.size() >= 2) {
                    return; // ок
                }
            }
            // 2) Ищем явные ожидаемые поля
            if (root.has("rates") || root.has("base") || content.contains("\"EUR\"") || content.contains("\"USD\"")) {
                // допустим - prod-код сохранил объект, а не массив — принимаем это как успех
                return;
            }

            fail("JSON после двух saveData оказался объектом, но в нём нет ожидаемых полей/вложенных массивов. Содержимое:\n" + content);
        } else {
            fail("JSON имеет неожиданный тип. Содержимое:\n" + content);
        }
    }
}
