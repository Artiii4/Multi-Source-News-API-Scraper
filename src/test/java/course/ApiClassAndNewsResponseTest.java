package course;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ApiClassAndNewsResponseTest {

    @Test
    void testApiClassEnumAndGetters() {
        assertEquals(ApiClass.CURRENCY, ApiClass.valueOf("CURRENCY"));
        assertEquals(ApiClass.NEWS, ApiClass.valueOf("NEWS"));
        assertEquals(ApiClass.WEATHER, ApiClass.valueOf("WEATHER"));

        // basic getter checks
        assertNotNull(ApiClass.CURRENCY.getApiResource());
        assertEquals(NewsResponse.class, ApiClass.NEWS.getResponseType());
    }

    @Test
    void testNewsResponseGettersAndArticle() {
        NewsResponse nr = new NewsResponse();
        assertNull(nr.getStatus());
        nr.setStatus("ok");
        assertEquals("ok", nr.getStatus());

        NewsResponse.Article a = new NewsResponse.Article();
        a.setTitle("T");
        a.setAuthor("A");
        NewsResponse.Source s = new NewsResponse.Source();
        s.setName("S");
        a.setSource(s);

        nr.setArticles(java.util.List.of(a));
        assertEquals(1, nr.getArticles().size());
        assertEquals("T", nr.getArticles().get(0).getTitle());
    }
}
