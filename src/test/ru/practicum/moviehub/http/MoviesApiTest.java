package ru.practicum.moviehub.http;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoviesApiTest {
    static MoviesServer server;

    @BeforeAll
    static void beforeAll() {
        server = new MoviesServer();
    }

    @BeforeEach
    void beforeEach() {
        server.start();
    }

    @AfterEach
    void afterEach() {
        server.stop();
    }

    @AfterAll
    static void afterAll() {

    }

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        HttpClient client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(20))
                            .build();
        //URI url = URI.create("https://localhost:8080/movies");
        URI url = URI.create("https://ya.ru");
        HttpRequest req = HttpRequest.newBuilder()
                            .GET()
                            .uri(url)
                            .version(HttpClient.Version.HTTP_1_1)
                            .header("Accept", "application/json")
                            .build();

        // Обработчик тела запроса
        HttpResponse.BodyHandler<String> responseBodyHandler =
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        // Отправьте запрос
        HttpResponse<String> resp = client.send(req, responseBodyHandler);

        // Допишите проверку кода ответа
        assertEquals(resp.statusCode(), 200, "GET /movies должен вернуть 200");

        // Допишите проверку заголовка Content-Type
        String contentTypeHeaderValue =
                resp.headers().firstValue("Content-Type").orElse("");
        assertEquals(contentTypeHeaderValue, "application/json; charset=UTF-8",
        "Content-Type должен содержать формат данных и кодировку");

        // проверка, что был возвращён массив
        String body = resp.body().trim();
        assertTrue(body.startsWith("[") && body.endsWith("]"),
                "Ожидается JSON-массив");
    }
}