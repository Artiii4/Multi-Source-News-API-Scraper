package course;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ApiFetcherNon200BodyTest {

    @Test
    void fetchDataReturnsNullOn500() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(500).setBody("err"));
            server.start();
            String url = server.url("/err").toString();

            ApiFetcher fetcher = new ApiFetcher(1, 1, List.of(), new DataSaverJSON());
            Method m = ApiFetcher.class.getDeclaredMethod("fetchData", String.class);
            m.setAccessible(true);
            String resp = (String) m.invoke(fetcher, url);
            assertNull(resp, "При 500 ожидается null (или эквивалент) от fetchData");
        }
    }
}
