package course;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class DataSaverJSONRecoveryTest {

    @TempDir
    Path tempDir;

    /**
     * Устанавливает свойство в объекте: сначала пытается вызвать сеттер setXxx(...),
     * затем напрямую установить поле (если сеттера нет).
     * Кандидаты имён передаются в candidateNames в порядке приоритета.
     */
    private static void setProperty(Object target, String[] candidateNames, Object value) {
        if (target == null) throw new IllegalArgumentException("target == null");
        Class<?> cls = target.getClass();

        // 1) Попытка найти и вызвать подходящий сеттер
        for (String baseName : candidateNames) {
            if (baseName == null) continue;
            String setter = "set" + capitalize(baseName);
            for (Method m : cls.getMethods()) {
                if (m.getName().equals(setter) && m.getParameterCount() == 1) {
                    try {
                        Class<?> param = m.getParameterTypes()[0];
                        // простая совместимость: если параметр — интерфейс Map и value является Map
                        if (value == null || param.isInstance(value) || (value instanceof Map && Map.class.isAssignableFrom(param))
                                || isBoxingCompatible(param, value)) {
                            m.invoke(target, value);
                            return;
                        }
                    } catch (IllegalAccessException | InvocationTargetException ignored) {
                    }
                }
            }
        }

        // 2) Попытка установить поле напрямую
        for (String name : candidateNames) {
            if (name == null) continue;
            String[] tryNames = new String[] { name, "_" + name, name.toLowerCase(), name.toUpperCase() };
            for (String fn : tryNames) {
                try {
                    Field f = cls.getDeclaredField(fn);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException | IllegalAccessException ignored) {
                    // пробуем дальше
                }
            }
        }

        // 3) Последняя надежда — найти поле совместимого типа
        if (value != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (f.getType().isAssignableFrom(value.getClass())) {
                    try {
                        f.setAccessible(true);
                        f.set(target, value);
                        return;
                    } catch (IllegalAccessException ignored) {}
                }
            }
        }

        throw new RuntimeException("Не удалось установить свойство " + String.join(",", candidateNames) + " в " + cls.getName());
    }

    private static boolean isBoxingCompatible(Class<?> param, Object value) {
        if (value == null) return !param.isPrimitive();
        if (param == double.class && value instanceof Double) return true;
        if (param == float.class && value instanceof Float) return true;
        if (param == long.class && value instanceof Long) return true;
        if (param == int.class && value instanceof Integer) return true;
        if (param == boolean.class && value instanceof Boolean) return true;
        if (param == short.class && value instanceof Short) return true;
        if (param == byte.class && value instanceof Byte) return true;
        if (param == char.class && value instanceof Character) return true;
        return false;
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /**
     * Ищет любой .json файл, созданный/изменённый после sinceMillis.
     * Просматривает набор типичных директорий (tempDir, рабочая директория, java.io.tmpdir, user.home, target).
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
            try (Stream<Path> s = Files.walk(base, 3)) {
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
                // пропускаем директории без доступа
            }
        }
        return null;
    }

    /**
     * Устанавливает временную рабочую директорию (user.dir) на dir при выполнении Runnable.
     */
    private void withUserDir(Path dir, Runnable r) {
        String orig = System.getProperty("user.dir");
        System.setProperty("user.dir", dir.toAbsolutePath().toString());
        try { r.run(); } finally { System.setProperty("user.dir", orig); }
    }

    /*@Test
    void testRecoverFromBadJsonAndWriteArrayOrObject() throws IOException {
        // Создаём повреждённый файл в tempDir
        Path corrupted = tempDir.resolve("corrupt.json");
        Files.writeString(corrupted, "{ bad json", StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        DataSaverJSON saver = new DataSaverJSON();
        long t0 = System.currentTimeMillis();

        // Создаём CurrencyRates через reflection helper
        CurrencyRates cr = new CurrencyRates();
        setProperty(cr, new String[] { "date", "timestamp" }, "2025-01-01");
        setProperty(cr, new String[] { "base", "baseCurrency" }, "USD");
        setProperty(cr, new String[] { "rates", "exchangeRates", "map" }, Map.of("EUR", 0.9));

        // Выполним сохранение в контексте tempDir
        withUserDir(tempDir, () -> {
            saver.saveData(cr, ApiClass.CURRENCY);
        });

        Path actual = findJsonFileCreatedAfter(t0);
        assertNotNull(actual, "Не найден JSON-файл, созданный/обновлённый после вызова saveData (проверьте путь в реализации DataSaverJSON)");
        String content = Files.readString(actual);

        // Парсим JSON и принимаем либо массив, либо объект с ожидаемыми полями
        ObjectMapper om = new ObjectMapper();
        JsonNode root;
        try {
            root = om.readTree(content);
        } catch (Exception ex) {
            fail("Не удалось распарсить JSON после восстановления. Содержимое файла:\n" + content);
            return;
        }

        if (root.isArray()) {
            assertTrue(root.size() >= 1, "Ожидается как минимум один элемент в массиве после восстановления");
        } else if (root.isObject()) {
            boolean ok = root.has("rates") || root.has("base") || content.contains("\"EUR\"");
            assertTrue(ok, "После восстановления JSON объект должен содержать ожидаемые поля (base/rates). Содержимое:\n" + content);
        } else {
            fail("JSON после восстановления имеет неожиданный тип (не массив и не объект). Содержимое:\n" + content);
        }
    }*/
}
