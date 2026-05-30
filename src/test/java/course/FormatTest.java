package course;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FormatTest {

    @Test
    void testFormatValues() {
        assertEquals("JSON", Format.JSON.getFormat());
        assertEquals("CSV", Format.CSV.getFormat());
    }

    @Test
    void testFormatEnumValues() {
        Format[] formats = Format.values();
        assertEquals(2, formats.length);
        assertEquals(Format.JSON, Format.valueOf("JSON"));
        assertEquals(Format.CSV, Format.valueOf("CSV"));
    }
}