import org.junit.jupiter.api.*;
import java.net.http.*;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class GeneratedTests {

    private static HttpClient httpClient;
    private static String baseUrl;
    private static Map<String, String> defaultHeaders = new HashMap<>();

    @BeforeAll
    static void setup() {
        httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

        baseUrl = "https://jsonplaceholder.typicode.com";

        defaultHeaders.put("Content-Type", "application/json; charset=UTF-8");
    }

    @Test
    void testGetSinglePost() throws Exception {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/posts/1"));

        defaultHeaders.forEach(requestBuilder::header);

        requestBuilder.method("GET", HttpRequest.BodyPublishers.noBody());

        HttpResponse<String> response = httpClient.send(requestBuilder.build(),
            HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type")
            .orElse("").contains("application/json"));
    }

    @Test
    void testDeletePost() throws Exception {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/posts/42"));

        defaultHeaders.forEach(requestBuilder::header);

        requestBuilder.method("DELETE", HttpRequest.BodyPublishers.noBody());

        HttpResponse<String> response = httpClient.send(requestBuilder.build(),
            HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
    }

}
