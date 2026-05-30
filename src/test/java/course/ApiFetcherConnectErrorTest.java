package course;

import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ApiFetcherConnectErrorTest {

    @Test
    void fetchDataConnectionErrorIsHandled() throws Exception {
        MockWebServer server = new MockWebServer();
        server.start();
        String url = server.url("/test").toString();
        // немедленно останавливаем сервер, чтобы клиент получил ошибку соединения
        server.shutdown();

        ApiFetcher fetcher = new ApiFetcher(1, 1, List.of(), new DataSaverJSON());
        Method m = ApiFetcher.class.getDeclaredMethod("fetchData", String.class);
        m.setAccessible(true);

        try {
            Object result = m.invoke(fetcher, url);
            // Если метод не бросил исключение, он может возвращать null при ошибке соединения.
            assertNull(result, "Ожидаем null или исключение при ошибке соединения");
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            assertNotNull(cause);
            assertTrue(cause instanceof java.io.IOException
                            || cause instanceof java.net.ConnectException
                            || cause instanceof RuntimeException,
                    "Ожидаем IOException/ConnectException или RuntimeException как причину InvocationTargetException");
        }
    }
}
