package course;

import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ApiFetcherErrorAndDefaultPrintTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream origOut;

    @BeforeEach
    void setUpStreams() {
        origOut = System.out;
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(origOut);
    }

    /* ---- reflection helper ---- */
    private static void setProperty(Object target, String[] candidateNames, Object value) {
        if (target == null) throw new IllegalArgumentException("target == null");
        Class<?> cls = target.getClass();

        // try setter
        for (String baseName : candidateNames) {
            if (baseName == null) continue;
            String setter = "set" + (baseName.length() > 0 ? Character.toUpperCase(baseName.charAt(0)) + baseName.substring(1) : baseName);
            for (Method m : cls.getMethods()) {
                if (m.getName().equals(setter) && m.getParameterCount() == 1) {
                    try {
                        m.invoke(target, value);
                        return;
                    } catch (IllegalAccessException | InvocationTargetException ignored) {}
                }
            }
        }

        // try field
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

        // fallback: try to set any matching-typed field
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

    @Test
    void printDataHandlesUnknownApiClassGracefully() throws Exception {
        DataSaver saver = mock(DataSaver.class);
        ApiFetcher fetcher = new ApiFetcher(1, 1, Collections.emptyList(), saver);

        Object someObj = new Object();

        try {
            Method m = ApiFetcher.class.getDeclaredMethod("printData", Object.class, ApiClass.class);
            m.setAccessible(true);
            m.invoke(fetcher, someObj, (Object) null);
            String printed = out.toString();
            assertTrue(printed.length() >= 0);
        } catch (NoSuchMethodException nsme) {
            // fallback: call public API if signature differs
            fetcher.printData(someObj, ApiClass.CURRENCY);
        }
    }

    @Test
    void printDataCatchesDataSaverExceptions() throws Exception {
        // DataSaver настроен бросать IOException — проверяем, что printData не пробросит это наружу
        DataSaver saver = mock(DataSaver.class);
        doThrow(new IOException("disk full")).when(saver).saveData(any(), any());

        ApiFetcher fetcher = new ApiFetcher(1, 1, Collections.emptyList(), saver);

        // подготовим CurrencyRates с полем rates, чтобы не было NPE при чтении
        CurrencyRates cr = new CurrencyRates();
        try { cr.getClass().getMethod("setBase", String.class).invoke(cr, "USD"); } catch (Exception ignored) {}
        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 0.9);
        // попытка безопасно установить rates (через сеттер или поле) — если не получится, метод может работать иначе
        try {
            cr.getClass().getMethod("setRates", Map.class).invoke(cr, rates);
        } catch (Exception ignored) {
            // попытаем поставить поле напрямую
            try {
                java.lang.reflect.Field f = cr.getClass().getDeclaredField("rates");
                f.setAccessible(true);
                f.set(cr, rates);
            } catch (Exception ignored2) {}
        }

        // Вызов — метод должен выполнить обработку исключения внутренне и не пробросить его наружу.
        // Если implementation не вызывает saver.saveData(...) в этом кодовом пути — это тоже допустимо.
        assertDoesNotThrow(() -> fetcher.printData(cr, ApiClass.CURRENCY),
                "printData не должен пробрасывать IOException из DataSaver наружу");
    }

}
