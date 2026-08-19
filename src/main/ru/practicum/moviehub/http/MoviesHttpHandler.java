package ru.practicum.moviehub.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.MovieValidationException;
import ru.practicum.moviehub.store.MoviesStore;

import static java.net.HttpURLConnection.*;

import java.io.IOException;
import java.util.List;

public class MoviesHttpHandler extends BaseHttpHandler {
    private MoviesStore moviesStore;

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
                response = handleGetRequest(exchange);
                statusCode = HTTP_OK;
                break;
            case "POST":
                if (!checkContentType(exchange)) return;
                try {
                    response = handlePostRequest(exchange);
                    statusCode = HTTP_CREATED;
                } catch (MovieValidationException e) {

                }
                break;
            default:
                sendNoContent(exchange, HTTP_BAD_METHOD);
                return;
        }
        sendJson(exchange, statusCode, response);
    }



    private String handleGetRequest(HttpExchange exchange) {
        Gson gson = new Gson();
        return gson.toJson(moviesStore.getAllMovies());
    }


    private String handlePostRequest(HttpExchange httpExchange) {
        /*
        String path = httpExchange.getRequestURI().getPath();
        // а из path — профессию и имя
        String profession = path.split("/")[2];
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
        return "[]";
    }

}
