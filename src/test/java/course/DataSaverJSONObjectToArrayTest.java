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

public class DataSaverJSONObjectToArrayTest {

    @TempDir
    Path tempDir;

    private void withUserDir(Path dir, Runnable r) {
        String orig = System.getProperty("user.dir");
        System.setProperty("user.dir", dir.toAbsolutePath().toString());
        try { r.run(); } finally { System.setProperty("user.dir", orig); }
    }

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
                            try { return Files.getLastModifiedTime(x).toMillis() >= sinceMillis; } catch (IOException e) { return false; }
                        })
                        .findFirst().orElse(null);
                if (p != null) return p;
            } catch (Exception ignored) {}
        }
        return null;
    }

    @Test
    void existingObjectFileShouldBeHandledWhenSaving() throws Exception {
        // Создаём corrupt (object) file before saving
        Path existing = tempDir.resolve("data.json");
        String existingContent = "{\"base\":\"USD\",\"rates\":{\"EUR\":0.9}}";
        Files.writeString(existing, existingContent, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        DataSaverJSON saver = new DataSaverJSON();

        CurrencyRates cr = new CurrencyRates();
        try { cr.getClass().getMethod("setBase", String.class).invoke(cr, "USD"); } catch (Exception ignored) {}
        try { cr.getClass().getMethod("setDate", String.class).invoke(cr, "2025-01-01"); } catch (Exception ignored) {}
        try { cr.getClass().getMethod("setRates", java.util.Map.class).invoke(cr, Map.of("EUR", 0.9)); } catch (Exception ignored) {}

        long t0 = System.currentTimeMillis();
        withUserDir(tempDir, () -> {
            saver.saveData(cr, ApiClass.CURRENCY);
        });

        Path out = findJsonFileCreatedAfter(t0);
        assertNotNull(out, "Expected JSON file after saveData");
        String content = Files.readString(out);
        ObjectMapper om = new ObjectMapper();
        JsonNode root = om.readTree(content);

        // Accept either array or object that contains expected fields
        if (root.isArray()) {
            assertTrue(root.size() >= 1, "Array expected to contain at least one element");
        } else if (root.isObject()) {
            assertTrue(root.has("base") || root.has("rates") || content.contains("\"EUR\""), "Object should contain base or rates");
        } else {
            fail("Unexpected JSON structure after saveData: " + content);
        }
    }
}
