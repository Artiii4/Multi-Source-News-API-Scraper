package course;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ApiFetcherFetchDataEdgeCasesTest {

    @Test
    void testFetchDataReturnsBodyOn200() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"ok\":true}"));
            server.start();

            String url = server.url("/test").toString();
            ApiFetcher fetcher = new ApiFetcher(1, 5, List.of(), new DataSaverJSON());
            Method m = ApiFetcher.class.getDeclaredMethod("fetchData", String.class);
            m.setAccessible(true);
            String body = (String) m.invoke(fetcher, url);
            assertNotNull(body);
            assertTrue(body.contains("\"ok\":true"));
        }
    }

    @Test
    void testFetchDataReturnsNullOnNon200() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(500).setBody("ServerError"));
            server.start();

            String url = server.url("/err").toString();
            ApiFetcher fetcher = new ApiFetcher(1, 5, List.of(), new DataSaverJSON());
            Method m = ApiFetcher.class.getDeclaredMethod("fetchData", String.class);
            m.setAccessible(true);
            String body = (String) m.invoke(fetcher, url);
            assertNull(body, "Для кода != 200 fetchData должен вернуть null (или null-эквивалент)");
        }
    }

    @Test
    void testFetchDataHandlesMalformedUrl() throws Exception {
        ApiFetcher fetcher = new ApiFetcher(1, 1, List.of(), new DataSaverJSON());
        Method m = ApiFetcher.class.getDeclaredMethod("fetchData", String.class);
        m.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> {
            m.invoke(fetcher, "ht!tp://bad_url");
        }, "Ожидаем InvocationTargetException при разборе некорректного URL");

        Throwable cause = ex.getCause();
        assertNotNull(cause);
        assertTrue(cause instanceof IllegalArgumentException || cause instanceof java.net.URISyntaxException,
                "Ожидаем, что причиной будет IllegalArgumentException или URISyntaxException");
    }
}
