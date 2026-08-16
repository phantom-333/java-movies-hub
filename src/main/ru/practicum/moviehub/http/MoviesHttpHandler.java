package ru.practicum.moviehub.http;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class MoviesHttpHandler extends BaseHttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {


        /*
        List<String> contentTypeValues = headers.get("Content-type");
        if ((contentTypeValues != null) && (contentTypeValues.contains("application/json"))) {
            System.out.println("Это JSON!");
        }
        */

        String response;
        int statusCode;
        String method = exchange.getRequestMethod();
        switch(method) {
            case "GET":
                response = handleGetRequest(exchange);
                statusCode = 200;
                break;
            case "POST":
                response = handlePostRequest(exchange);
                statusCode = 200;
                break;
            default:
                sendNoContent(exchange, 405);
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
