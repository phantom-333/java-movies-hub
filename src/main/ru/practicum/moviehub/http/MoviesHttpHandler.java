package ru.practicum.moviehub.http;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.MovieNotFound;
import ru.practicum.moviehub.api.MovieValidationException;
import ru.practicum.moviehub.api.RequestFormatError;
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
    private static final int MAX_QUERY_PARTS = 2;
    private static final int QUERY_KEY_INDEX = 0;
    private static final int QUERY_VALUE_INDEX = 1;
    private static final String QUERY_STR = "year";

    public MoviesHttpHandler(MoviesStore moviesStore) {
        this.moviesStore = moviesStore;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String response;
        int statusCode;
        String method = exchange.getRequestMethod();
        switch (method) {
            case "GET":
                try {
                    response = handleGetRequest(exchange);
                    statusCode = HTTP_OK;
                } catch (RequestFormatError e) {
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
            case "DELETE":
                try {
                    handleDeleteRequest(exchange);
                    sendNoContent(exchange, HTTP_NO_CONTENT);
                    return;
                } catch (RequestFormatError e) {
                    response = e.getMessage();
                    statusCode = HTTP_BAD_REQUEST;
                } catch (MovieNotFound e) {
                    response = e.getMessage();
                    statusCode = HTTP_NOT_FOUND;
                }
                break;
            default:
                sendNoContent(exchange, HTTP_BAD_METHOD);
                return;
        }
        sendJson(exchange, statusCode, response);
    }

    private String handleGetRequest(HttpExchange exchange) throws RequestFormatError, MovieNotFound {
        Gson gson = new Gson();
        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getQuery();
        if (END_POINT.equals(path) && query == null) {
            return gson.toJson(moviesStore.getAllMovies());
        }
        String[] endpointParts = path.split("/");
        if (endpointParts.length > PARTS_NUM_FOR_GET_ID_MOVIE) {
            int id;
            try {
                id = Integer.parseInt(endpointParts[PARTS_NUM_FOR_GET_ID_MOVIE]);
            } catch (NumberFormatException e) {
                throw new RequestFormatError("Некорректный ID");
            }
            Optional<Movie> movieOpt = moviesStore.getMovieById(id);
            if (movieOpt.isPresent()) {
                return gson.toJson(movieOpt.get());
            } else {
                throw new MovieNotFound("Фильм не найден");
            }
        } else {
            String[] queryParts = query.split("=");
            if (queryParts.length == MAX_QUERY_PARTS && QUERY_STR.equals(queryParts[QUERY_KEY_INDEX])) {
                int year;
                try {
                    year = Integer.parseInt(queryParts[QUERY_VALUE_INDEX]);
                } catch (NumberFormatException e) {
                    throw new RequestFormatError("Некорректный параметр запроса — 'year'");
                }
                return gson.toJson(moviesStore.getMoviesByYear(year));
            }
            throw new RequestFormatError("Некорректный параметр запроса — 'year'");
        }
    }

    private String handlePostRequest(HttpExchange exchange) throws IOException, MovieValidationException {
        Gson gson = new Gson();
        Movie newMovie = gson.fromJson(getBody(exchange), Movie.class);
        moviesStore.addMovie(newMovie);
        ResponsePost responsePost = new ResponsePost(newMovie.hashCode(), newMovie);
        return gson.toJson(responsePost);
    }

    private void handleDeleteRequest(HttpExchange exchange) throws RequestFormatError, MovieNotFound {
        String path = exchange.getRequestURI().getPath();
        String[] endpointParts = path.split("/");
        if (endpointParts.length <= PARTS_NUM_FOR_GET_ID_MOVIE) {
            throw new RequestFormatError("Некорректный формат запроса на удаление");
        }
        int id;
        try {
            id = Integer.parseInt(endpointParts[PARTS_NUM_FOR_GET_ID_MOVIE]);
        } catch (NumberFormatException e) {
            throw new RequestFormatError("Некорректный ID");
        }
        if (!moviesStore.deleteMovieById(id)) {
            throw new MovieNotFound("Фильм не найден");
        }
    }
}
