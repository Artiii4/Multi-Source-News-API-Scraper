package course;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class DataSaverAlternativeCSVAppendMultipleArticlesTest {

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
                            try {
                                return Files.getLastModifiedTime(x).toMillis() >= sinceMillis;
                            } catch (IOException e) {
                                return false;
                            }
                        })
                        .findFirst().orElse(null);
                if (p != null) return p;
            } catch (AccessDeniedException | SecurityException ignored) {
                // пропускаем папки без доступа
            }
        }
        return null;
    }

    @Test
    void multipleNewsArticlesProduceMultipleLines() throws IOException {
        DataSaverAlternativeCSV saver = new DataSaverAlternativeCSV();
        NewsResponse news = new NewsResponse();
        NewsResponse.Article a1 = new NewsResponse.Article();
        a1.setTitle("T1"); a1.setPublishedAt("p1");
        NewsResponse.Article a2 = new NewsResponse.Article();
        a2.setTitle("T2"); a2.setPublishedAt("p2");
        news.setArticles(List.of(a1, a2));

        long t0 = System.currentTimeMillis();
        withUserDir(tempDir, () -> {
            saver.saveData(news, ApiClass.NEWS);
        });

        Path file = findCsvFileCreatedAfter(t0);
        assertNotNull(file, "Не найден .csv файл, созданный/обновлённый после saver.saveData — проверь, куда пишет DataSaverAlternativeCSV");

        String content = Files.readString(file);
        assertTrue(content.contains("T1") && content.contains("T2"), "Обе статьи (T1 и T2) должны присутствовать в CSV. Файл: " + file);
    }
}
