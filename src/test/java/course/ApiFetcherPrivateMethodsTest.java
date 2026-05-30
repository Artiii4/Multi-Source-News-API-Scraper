package course;

import org.junit.jupiter.api.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ApiFetcherPrivateMethodsTest {

    private ApiFetcher fetcher;
    private CapturingDataSaver capturingSaver;

    static class CapturingDataSaver implements DataSaver {
        public Object lastObject;
        public ApiClass lastClass;
        @Override
        public void saveData(Object data, ApiClass apiClass) {
            this.lastObject = data;
            this.lastClass = apiClass;
        }
    }

    @BeforeEach
    void setup() {
        capturingSaver = new CapturingDataSaver();
        fetcher = new ApiFetcher(1, 1000L, Collections.emptyList(), capturingSaver);
    }

    @Test
    void testFetchDataInvalidHostReturnsNull() throws Exception {
        Method fetchData = ApiFetcher.class.getDeclaredMethod("fetchData", String.class);
        fetchData.setAccessible(true);

        Object result = fetchData.invoke(fetcher, "http://nonexistent.invalid.localhost");

        assertNull(result, "fetchData should return null on network error / unknown host");
    }

    @Test
    void testPrintDataCurrencyDateNull() throws Exception {
        Method printData = ApiFetcher.class.getDeclaredMethod("printData", Object.class, ApiClass.class);
        printData.setAccessible(true);

        CurrencyRates cr = new CurrencyRates();
        cr.setDate(null);
        Map<String, Double> rates = new HashMap<>();
        rates.put("EUR", 1.2345);
        cr.setRates(rates);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream oldOut = System.out;
        try (PrintStream ps = new PrintStream(baos)) {
            System.setOut(ps);
            printData.invoke(fetcher, cr, ApiClass.CURRENCY);
        } finally {
            System.setOut(oldOut);
        }

        String out = baos.toString();
        assertTrue(out.contains("Currency data"), "should print currency info");
        assertTrue(out.contains("N/A") || out.contains("null") == false, "date null should be represented as N/A or handled gracefully");
    }

    @Test
    void testSaveDataCallsDataSaver() throws Exception {
        Method saveDataMethod = ApiFetcher.class.getDeclaredMethod("saveData", Object.class, ApiClass.class);
        saveDataMethod.setAccessible(true);

        CurrencyRates cr = new CurrencyRates();
        cr.setDate("2025-05-05");
        cr.setRates(new HashMap<>());
        saveDataMethod.invoke(fetcher, cr, ApiClass.CURRENCY);

        assertNotNull(capturingSaver.lastObject, "DataSaver.saveData must be called");
        assertEquals(ApiClass.CURRENCY, capturingSaver.lastClass, "saved ApiClass must match");
    }
}
