package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpExchange;
import static java.net.HttpURLConnection.*;

import java.io.IOException;
import java.util.List;

public class MoviesHttpHandler extends BaseHttpHandler {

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
                response = handlePostRequest(exchange);
                statusCode = HTTP_CREATED;
                break;
            default:
                sendNoContent(exchange, HTTP_BAD_METHOD);
                return;
        }
        sendJson(exchange, statusCode, response);
    }



    private static String handleGetRequest(HttpExchange exchange) {
        return "[]";
    }


    private static String handlePostRequest(HttpExchange httpExchange) throws IOException {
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
