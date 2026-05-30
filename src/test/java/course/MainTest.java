package course;

import com.ginsberg.junit.exit.ExpectSystemExitWithStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        outContent.reset();
        errContent.reset();
    }

    @Test
    @ExpectSystemExitWithStatus(1)
    void testMainInsufficientArguments() {
        String[] args = {"1", "60", "JSON"};
        Main.main(args);
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("Necessary parameters: <threads> <timeout_seconds> <format> <api1> [api2] ..."));
        assertTrue(errOutput.contains("APIs: CURRENCY NEWS WEATHER"));
    }

    @Test
    @ExpectSystemExitWithStatus(1)
    void testMainInvalidFormat() {
        String[] args = {"1", "60", "INVALID", "CURRENCY"};
        Main.main(args);
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("Error:"));
        assertTrue(errOutput.contains("No enum constant org.example.Format.INVALID"));
    }

    @Test
    @ExpectSystemExitWithStatus(1)
    void testMainInvalidApi() {
        String[] args = {"1", "60", "JSON", "INVALID"};
        Main.main(args);
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("Error:"));
        assertTrue(errOutput.contains("No enum constant org.example.ApiClass.INVALID"));
    }

    @Test
    void testMainValidArguments() {
        System.setProperty("test.mode", "true");
        String[] args = {"2", "30", "CSV", "WEATHER", "NEWS"};
        assertDoesNotThrow(() -> Main.main(args));
        assertFalse(errContent.toString().contains("Error:"));
        System.clearProperty("test.mode");
    }
}