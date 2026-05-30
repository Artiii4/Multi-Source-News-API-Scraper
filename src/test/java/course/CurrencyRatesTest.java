package course;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

public class CurrencyRatesTest {

    @Test
    void testCurrencyRatesGettersAndSetters() {
        CurrencyRates rates = new CurrencyRates();

        // Test setters and getters
        rates.setDate("2023-01-01");
        Map<String, Double> ratesMap = new HashMap<>();
        ratesMap.put("EUR", 0.85);
        ratesMap.put("GBP", 0.75);
        rates.setRates(ratesMap);

        assertEquals("2023-01-01", rates.getDate());
        assertEquals(0.85, rates.getRates().get("EUR"));
        assertEquals(0.75, rates.getRates().get("GBP"));
    }

    @Test
    void testCurrencyRatesWithNullValues() {
        CurrencyRates rates = new CurrencyRates();

        assertNull(rates.getDate());
        assertNull(rates.getRates());

        rates.setDate(null);
        rates.setRates(null);

        assertNull(rates.getDate());
        assertNull(rates.getRates());
    }

    @Test
    void testCurrencyRatesWithEmptyMap() {
        CurrencyRates rates = new CurrencyRates();
        rates.setRates(new HashMap<>());

        assertTrue(rates.getRates().isEmpty());
    }
}