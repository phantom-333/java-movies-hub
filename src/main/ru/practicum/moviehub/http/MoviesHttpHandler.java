package ru.practicum.moviehub.http;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.MovieNotFound;
import ru.practicum.moviehub.api.MovieValidationException;
import ru.practicum.moviehub.api.ParseNumberError;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import static java.net.HttpURLConnection.*;

import java.io.IOException;
import java.util.Optional;

public class MoviesHttpHandler extends BaseHttpHandler {
    private MoviesStore moviesStore;
    public static final String END_POINT = "/movies";
    private static final int PARTS_NUM_FOR_GET_ID_MOVIE = 2;
    private static final int HTTP_UNPROCESSABLE_ENTITY = 422;

    public MoviesHttpHandler(MoviesStore moviesStore) {
        this.moviesStore = moviesStore;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String response;
        int statusCode;
        String method = exchange.getRequestMethod();
        switch(method) {
            case "GET":
                try {
                    response = handleGetRequest(exchange);
                    statusCode = HTTP_OK;
                } catch (ParseNumberError e) {
                    response = e.getMessage();
                    statusCode = HTTP_BAD_REQUEST;
                } catch (MovieNotFound e) {
                    response = e.getMessage();
                    statusCode = HTTP_NOT_FOUND;
                }
                break;
            case "POST":
                if (!checkContentType(exchange)) return;
                try {
                    response = handlePostRequest(exchange);
                    statusCode = HTTP_CREATED;
                } catch (JsonSyntaxException e) {
                    response = "Некорректный формат JSON-запроса";
                    statusCode = HTTP_BAD_REQUEST;
                } catch (MovieValidationException e) {
                    Gson gson = new Gson();
                    if (moviesStore.getErrorResponse().isPresent()) {
                        response = gson.toJson(moviesStore.getErrorResponse().get());
                        statusCode = HTTP_UNPROCESSABLE_ENTITY;
                    } else {
                        sendNoContent(exchange, HTTP_INTERNAL_ERROR);
                        return;
                    }
                } catch (IOException e) {
                    sendNoContent(exchange, HTTP_INTERNAL_ERROR);
                    return;
                }
                break;
            default:
                sendNoContent(exchange, HTTP_BAD_METHOD);
                return;
        }
        sendJson(exchange, statusCode, response);
    }

    private String handleGetRequest(HttpExchange exchange) throws ParseNumberError, MovieNotFound {
        Gson gson = new Gson();
        String path = exchange.getRequestURI().getPath();
        if (END_POINT.equals(path)) {
            return gson.toJson(moviesStore.getAllMovies());
        }
        String[] endpointParts = path.split("/");
        if (endpointParts.length > PARTS_NUM_FOR_GET_ID_MOVIE) {
            int id;
            try {
                id = Integer.parseInt(endpointParts[PARTS_NUM_FOR_GET_ID_MOVIE]);
            } catch (NumberFormatException e) {
                throw new ParseNumberError("Некорректный ID");
            }
            Optional<Movie> movieOpt = moviesStore.getMovieById(id);
            if (movieOpt.isPresent()) {
                return gson.toJson(movieOpt.get());
            } else {
                throw new MovieNotFound("Фильм не найден");
            }
        } else {
            String[] queryParts = exchange.getRequestURI().getQuery().split("=");
            if (queryParts.length == 2 && queryParts[0].equals("year")) {
                int year;
                try {
                    year = Integer.parseInt(queryParts[1]);
                } catch (NumberFormatException e) {
                    throw new ParseNumberError("Некорректный параметр запроса — 'year'");
                }
                System.out.println(moviesStore.getMoviesByYear(year));
                return gson.toJson(moviesStore.getMoviesByYear(year));
            }
        }
        return "[]";
        /*
        String name = path.split("/")[3];

        // извлеките тело запроса
        InputStream inputStream = httpExchange.getRequestBody();
        String body = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

        // объедините полученные данные из тела и пути запроса
        String response = body + ", " + profession + " " + name + "! ";

        // извлеките заголовок и в зависимости от условий дополните ответ
        List<String> wishGoodDay = httpExchange.getRequestHeaders().get("X-Wish-Good-Day");
        // верните полученную строку ответа
        if (wishGoodDay.size() == 1 && wishGoodDay.get(0).equals("true")) {
            response += "Хорошего дня!";
        }
        return response;
        */


    }

    private String handlePostRequest(HttpExchange exchange) throws IOException, MovieValidationException {
        Gson gson = new Gson();
        Movie newMovie = gson.fromJson(getBody(exchange), Movie.class);
        moviesStore.addMovie(newMovie);
        ResponsePost responsePost = new ResponsePost(newMovie.hashCode(), newMovie);
        return gson.toJson(responsePost);
    }

    private static class ResponsePost {
        public int id;
        public Movie movie;
        public ResponsePost(int id, Movie movie) {
            this.id = id;
            this.movie = movie;
        }
    }

}
