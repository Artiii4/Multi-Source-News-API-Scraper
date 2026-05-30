package course;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

public class DataSaverAlternativeCSVEmptyNewsTest {

    @TempDir
    Path tempDir;

    private void withUserDir(Path dir, Runnable r) {
        String orig = System.getProperty("user.dir");
        System.setProperty("user.dir", dir.toAbsolutePath().toString());
        try { r.run(); } finally { System.setProperty("user.dir", orig); }
    }

    @Test
    void newsWithNoArticlesDoesNotCreateFile() throws IOException {
        DataSaverAlternativeCSV saver = new DataSaverAlternativeCSV();
        NewsResponse news = new NewsResponse();
        news.setArticles(null); // или Collections.emptyList();

        withUserDir(tempDir, () -> {
            saver.saveData(news, ApiClass.NEWS);
        });

        try (DirectoryStream<Path> ds = Files.newDirectoryStream(tempDir)) {
            boolean any = ds.iterator().hasNext();
            assertFalse(any, "При отсутствии статей файл не должен создаваться");
        }
    }
}
