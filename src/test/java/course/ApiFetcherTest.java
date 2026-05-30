package course;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import course.api.ApiResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ApiFetcherTest {

    @Mock
    private DataSaver dataSaver;

    @Mock
    private ApiResource apiResource;

    private ApiFetcher apiFetcher;

    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errorStream = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outputStream));
        System.setErr(new PrintStream(errorStream));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        outputStream.reset();
        errorStream.reset();
    }

    @Test
    void testApiFetcherInitialization() {
        apiFetcher = new ApiFetcher(1, 1, List.of(), dataSaver);
        assertNotNull(apiFetcher);
    }

    @Test
    void testFetchDataSuccess() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setBody("{\"test\": \"value\"}").setResponseCode(200));
            server.start();
            String url = server.url("/").toString();

            apiFetcher = new ApiFetcher(1, 1, List.of(), dataSaver);
            String result = apiFetcher.fetchData(url);

            assertEquals("{\"test\": \"value\"}", result);
            assertTrue(server.takeRequest().getPath().contains("/"));
        }
    }

    @Test
    void testFetchDataHttpError() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(500));
            server.start();
            String url = server.url("/").toString();

            apiFetcher = new ApiFetcher(1, 1, List.of(), dataSaver);
            String result = apiFetcher.fetchData(url);

            assertNull(result);
            String errorOutput = errorStream.toString();
            assertTrue(errorOutput.contains("HTTP error for"));
            assertTrue(errorOutput.contains("code 500"));
        }
    }

   /* @Test
    void testFetchDataException() throws Exception {
        // Invalid URL to cause exception
        apiFetcher = new ApiFetcher(1, 1, List.of(), dataSaver);
        String result = apiFetcher.fetchData("invalid_url");

        assertNull(result);
        String errorOutput = errorStream.toString();
        assertTrue(errorOutput.contains("Error fetching"));
    }*/

    @Test
    void testPrintDataCurrency() {
        CurrencyRates rates = new CurrencyRates();
        rates.setDate("2025-09-22");
        rates.setRates(Map.of("EUR", 1.1, "GBP", 1.3, "JPY", 140.0, "CNY", 7.0));

        apiFetcher = new ApiFetcher(1, 1, List.of(), dataSaver);
        apiFetcher.printData(rates, ApiClass.CURRENCY);

        String output = outputStream.toString();
        assertTrue(output.contains("Currency data: 2025-09-22 | EUR: 1.1 | GBP: 1.3 | JPY: 140.0 | CNY: 7.0"));
    }

    @Test
    void testPrintDataNews() {
        NewsResponse news = new NewsResponse();
        NewsResponse.Article article = new NewsResponse.Article();
        article.setPublishedAt("2025-09-22T10:00:00Z");
        article.setTitle("Test Title");
        article.setAuthor("Test Author");
        NewsResponse.Source source = new NewsResponse.Source();
        source.setName("Test Source");
        article.setSource(source);
        article.setUrl("http://test.com");
        news.setArticles(List.of(article));

        apiFetcher = new ApiFetcher(1, 1, List.of(), dataSaver);
        apiFetcher.printData(news, ApiClass.NEWS);

        String output = outputStream.toString();
        assertTrue(output.contains("News: 2025-09-22T10:00:00Z | Test Title | Test Author | Test Source | http://test.com"));
    }

    @Test
    void testShutdown() throws Exception {
        apiFetcher = new ApiFetcher(2, 1, List.of(), dataSaver);
        apiFetcher.shutdown();

        Field executorField = ApiFetcher.class.getDeclaredField("executor");
        executorField.setAccessible(true);
        ExecutorService executor = (ExecutorService) executorField.get(apiFetcher);
        assertTrue(executor.isShutdown());
    }


}