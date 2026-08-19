package ru.practicum.moviehub.http;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.reflect.TypeToken;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class MovieTypeToken extends TypeToken<List<Movie>> {}

public class MoviesApiTest {
    private static final int DEFAULT_PORT = 8080;
    static MoviesServer server;
    static HttpClient client;
    static final String SERVER_ADDRESS = "http://localhost:" + DEFAULT_PORT;
    static final String CONTENT_TYPE = "application/json; charset=UTF-8";
    static MoviesStore moviesStore;

    @BeforeAll
    static void beforeAll() {
        moviesStore = new MoviesStore();
        server = new MoviesServer(moviesStore, DEFAULT_PORT);
        server.start();
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    @BeforeEach
    void beforeEach() {
        moviesStore.clear();
    }

    @AfterEach
    void afterEach() {

    }

    @AfterAll
    static void afterAll() {
        server.stop();
    }

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        HttpRequest req = HttpRequest.newBuilder()
                            .GET()
                            .uri(url)
                            .version(HttpClient.Version.HTTP_1_1)
                            .header("Accept", "application/json")
                            .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(200, response.statusCode(), "GET /movies должен вернуть 200");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        String body = response.body().trim();
        assertTrue(body.startsWith("[") && body.endsWith("]"),
                "Ожидается JSON-массив");
    }

    @Test
    void getAllMoviesFromMoviesStore_returnsJsonArray() throws Exception {
        moviesStore.addMovie("Джентльмены", 2019);
        moviesStore.addMovie("Области тьмы", 2011);
        moviesStore.addMovie("Джокер", 2019);

        URI url = URI.create(SERVER_ADDRESS + "/movies");
        HttpRequest req = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(200, response.statusCode(), "GET /movies должен вернуть 200");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonArray(), "Ожидается JSON-массив");

        Gson gson = new Gson();
        if (jsonElement.isJsonArray()) {
            List<Movie> receivedArrayMovies = gson.fromJson(response.body(), new MovieTypeToken().getType());
            assertEquals(moviesStore.getAllMovies(), receivedArrayMovies,
                    "Полученный от сервера массив JSON не соответствует исходному списку фильмов");
        }
    }

    @Test
    void postMovies_whenGoodFormat_returnsID_and_201() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Movie gentlemen = new Movie("Джентльмены", 2019);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(gentlemen);
        HttpRequest req = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(201, response.statusCode(), "POST /movies должен вернуть 201");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonObject(), "Ожидается JSON-объект");

        if (jsonElement.isJsonObject()) {
            int id = jsonElement.getAsJsonObject().get("ID").getAsInt();
            assertEquals(gentlemen.hashCode(), id,"Неверный ID фильма");
            Movie receivedMovie = gson.fromJson(jsonElement.getAsJsonObject().get("Movie").getAsJsonObject().toString(), Movie.class);
            assertEquals(gentlemen, receivedMovie,"Добавленный в список фильм не соответствует отправленному");
        }
    }

    @Test
    void putMovies_returnsMethodNotAllowed_405() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Movie badMovie = new Movie("  ", 1700);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(badMovie);
        HttpRequest req = HttpRequest.newBuilder()
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(405, response.statusCode(), "PUT /movies должен вернуть 405");
    }


    @Test
    void postMovies_whenUnsupportedMediaType_returns_415() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Movie badMovie = new Movie("  ", 1700);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(badMovie);
        HttpRequest req = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "text/html")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(415, response.statusCode(), "POST /movies с неправильным типом контента должен вернуть 415");
    }

    @Test
    void postMovies_whenEmptyTitle_returnsErrorMessage() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Movie badMovie = new Movie("  ", 2000);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(badMovie);
        HttpRequest req = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(422, response.statusCode(), "POST /movies должен вернуть 422");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonObject(), "Ожидается JSON-объект");

        if (jsonElement.isJsonObject()) {
            ErrorResponse errorResponse = gson.fromJson(response.body(), ErrorResponse.class);
            assertEquals("Ошибка валидации", errorResponse.getError(),
                    "Полученный от сервера тип ошибки не соответствует спецификации");
            assertEquals("Название фильма не должно быть пустым", errorResponse.getDetails().getFirst(),
                    "Полученная от сервера детализация ошибки не соответствует спецификации");
        }
    }

    @Test
    void postMovies_whenTitleTooLong_returnsErrorMessage() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Movie badMovie = new Movie("A".repeat(101), 2000);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(badMovie);
        HttpRequest req = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(422, response.statusCode(), "POST /movies должен вернуть 422");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonObject(), "Ожидается JSON-объект");

        if (jsonElement.isJsonObject()) {
            ErrorResponse errorResponse = gson.fromJson(response.body(), ErrorResponse.class);
            assertEquals("Ошибка валидации", errorResponse.getError(),
                    "Полученный от сервера тип ошибки не соответствует спецификации");
            assertEquals("Название фильма должно быть не длиннее 100 символов", errorResponse.getDetails().getFirst(),
                    "Полученная от сервера детализация ошибки не соответствует спецификации");
        }
    }

    @Test
    void postMovies_whenTooEarlyYear_returnsErrorMessage() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Movie badMovie = new Movie("Древний фильм", 1200);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(badMovie);
        HttpRequest req = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(422, response.statusCode(), "POST /movies должен вернуть 422");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonObject(), "Ожидается JSON-объект");

        if (jsonElement.isJsonObject()) {
            ErrorResponse errorResponse = gson.fromJson(response.body(), ErrorResponse.class);
            assertEquals("Ошибка валидации", errorResponse.getError(),
                    "Полученный от сервера тип ошибки не соответствует спецификации");
            assertEquals("Год выпуска фильма не может быть ранее 1888 года", errorResponse.getDetails().getFirst(),
                    "Полученная от сервера детализация ошибки не соответствует спецификации");
        }
    }

    @Test
    void postMovies_whenTooLateYear_returnsErrorMessage() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Movie badMovie = new Movie("Фильм из будущего", LocalDate.now().getYear() + 2);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(badMovie);
        HttpRequest req = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(422, response.statusCode(), "POST /movies должен вернуть 422");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonObject(), "Ожидается JSON-объект");

        if (jsonElement.isJsonObject()) {
            ErrorResponse errorResponse = gson.fromJson(response.body(), ErrorResponse.class);
            assertEquals("Ошибка валидации", errorResponse.getError(),
                    "Полученный от сервера тип ошибки не соответствует спецификации");
            assertEquals("Год выпуска фильма не должен быть позднее " + (LocalDate.now().getYear() + 1) + " года",
                    errorResponse.getDetails().getFirst(),
                    "Полученная от сервера детализация ошибки не соответствует спецификации");
        }
    }

    @Test
    void postMovies_whenWrongJson_returnsErrorMessage() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies");
        Gson gson = new Gson();
        HttpRequest req = HttpRequest.newBuilder()
                .POST(HttpRequest.BodyPublishers.ofString("--- Здесь должен быть JSON, но его тут нет ---"))
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(422, response.statusCode(), "POST /movies должен вернуть 422");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonObject(), "Ожидается JSON-объект");

        if (jsonElement.isJsonObject()) {
            ErrorResponse errorResponse = gson.fromJson(response.body(), ErrorResponse.class);
            assertEquals("Неверный формат запроса", errorResponse.getError(),
                    "Полученный от сервера тип ошибки не соответствует спецификации");
            assertEquals("Некорректный формат JSON",
                    errorResponse.getDetails().getFirst(),
                    "Полученная от сервера детализация ошибки не соответствует спецификации");
        }
    }

    @Test
    void getMoviesById_returnsMovie() throws Exception {
        Movie gentlemen = new Movie("Джентльмены", 2019);
        moviesStore.addMovie(gentlemen);
        moviesStore.addMovie("Области тьмы", 2011);
        moviesStore.addMovie("Джокер", 2019);
        Gson gson = new Gson();

        URI url = URI.create(SERVER_ADDRESS + "/movies/" + gentlemen.hashCode());
        HttpRequest req = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(200, response.statusCode(), "GET /movies должен вернуть 200");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonObject(), "Ожидается JSON-объект");

        if (jsonElement.isJsonObject()) {
            Movie receivedMovie = gson.fromJson(response.body(), Movie.class);
            assertEquals(gentlemen, receivedMovie,
                    "Полученный от сервера ответ не соответствует запрошенному по ID фильму");
        }
    }

    @Test
    void getMoviesByNonExistentId_returnsNotFound_404() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies/0");
        HttpRequest req = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(404, response.statusCode(), "GET /movies должен вернуть 404");
        assertEquals("Фильм не найден", response.body(), "Ответ сервера не соответствует спецификации");
    }

    @Test
    void getMoviesByWrongId_returnsBadRequest_400() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies/Чебурашка");
        HttpRequest req = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(400, response.statusCode(), "GET /movies должен вернуть 400");
        assertEquals("Некорректный ID", response.body(), "Ответ сервера не соответствует спецификации");
    }

    @Test
    void deleteMoviesById_returns_204() throws Exception {
        Movie gentlemen = new Movie("Джентльмены", 2019);
        moviesStore.addMovie(gentlemen);
        URI url = URI.create(SERVER_ADDRESS + "/movies/" + gentlemen.hashCode());
        HttpRequest req = HttpRequest.newBuilder()
                .DELETE()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(204, response.statusCode(), "DELETE /movies должен вернуть 204");
    }

    @Test
    void deleteMoviesByWrongId_returns_404() throws Exception {
        Movie gentlemen = new Movie("Джентльмены", 2019);
        moviesStore.addMovie(gentlemen);
        URI url = URI.create(SERVER_ADDRESS + "/movies/0");
        HttpRequest req = HttpRequest.newBuilder()
                .DELETE()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(404, response.statusCode(), "DELETE /movies должен вернуть 404");
    }

    @Test
    void getMoviesByYear_returnsMovies() throws Exception {
        Movie gentlemen = new Movie("Джентльмены", 2019);
        Movie joker = new Movie("Джокер", 2019);
        Movie limitless = new Movie("Области тьмы", 2011);
        moviesStore.addMovie(gentlemen);
        moviesStore.addMovie(limitless);
        moviesStore.addMovie(joker);
        Gson gson = new Gson();

        URI url = URI.create(SERVER_ADDRESS + "/movies?year=2019");
        HttpRequest req = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(200, response.statusCode(), "GET /movies должен вернуть 200");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonArray(), "Ожидается JSON-массив");

        if (jsonElement.isJsonArray()) {
            List<Movie> receivedArrayMovies = gson.fromJson(response.body(), new MovieTypeToken().getType());
            assertTrue(receivedArrayMovies.contains(gentlemen),
                    "Полученный от сервера массив JSON не соответствует списку фильмов, отсортированному по заданному году");
            assertTrue(receivedArrayMovies.contains(joker),
                    "Полученный от сервера массив JSON не соответствует списку фильмов, отсортированному по заданному году");
            assertFalse(receivedArrayMovies.contains(limitless),
                    "Полученный от сервера массив JSON не соответствует списку фильмов, отсортированному по заданному году");
        }
    }

    @Test
    void getMoviesByYear_whenNoMovies_returnsEmptyArray() throws Exception {
        Movie gentlemen = new Movie("Джентльмены", 2019);
        Movie joker = new Movie("Джокер", 2019);
        Movie limitless = new Movie("Области тьмы", 2011);
        moviesStore.addMovie(gentlemen);
        moviesStore.addMovie(limitless);
        moviesStore.addMovie(joker);

        URI url = URI.create(SERVER_ADDRESS + "/movies?year=1900");
        HttpRequest req = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(200, response.statusCode(), "GET /movies должен вернуть 200");

        String contentTypeHeaderValue = response.headers().firstValue("Content-Type").orElse("");
        assertEquals(CONTENT_TYPE, contentTypeHeaderValue,
                "Content-Type должен содержать формат данных и кодировку");

        JsonElement jsonElement = assertDoesNotThrow(()-> JsonParser.parseString(response.body()),
                "Формат ответа не соответствует спецификации JSON");

        assertTrue(jsonElement.isJsonArray(), "Ожидается JSON-массив");

        if (jsonElement.isJsonArray()) {
            assertTrue(jsonElement.getAsJsonArray().isEmpty(),"Полученный от сервера массив не пустой");
        }
    }

    @Test
    void getMoviesByWrongYear_returnsBadRequest_400() throws Exception {
        URI url = URI.create(SERVER_ADDRESS + "/movies?year=BadYear");
        HttpRequest req = HttpRequest.newBuilder()
                .GET()
                .uri(url)
                .version(HttpClient.Version.HTTP_1_1)
                .header("Accept", "application/json")
                .build();
        HttpResponse.BodyHandler<String> responseBodyHandler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> response = client.send(req, responseBodyHandler);

        assertEquals(400, response.statusCode(), "GET /movies должен вернуть 400");
        assertEquals("Некорректный параметр запроса — 'year'", response.body(),
                "Ответ сервера не соответствует спецификации");
    }

}

