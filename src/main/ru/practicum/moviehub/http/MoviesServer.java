package ru.practicum.moviehub.http;
import java.io.IOException;
import com.sun.net.httpserver.HttpServer;
import ru.practicum.moviehub.store.MoviesStore;

import java.net.InetSocketAddress;

public class MoviesServer {
    private final HttpServer server;
    private static final String END_POINT = "/movies";
    private static final int DEFAULT_PORT = 8080;

    public MoviesServer() {
        this(new MoviesStore(), DEFAULT_PORT);
    }

    public MoviesServer(MoviesStore moviesStore, int port) {
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext(END_POINT, new MoviesHttpHandler());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать HTTP-сервер", e);
        }
    }

    public void start() {
        server.start();
        System.out.println("Сервер запущен");
    }

    public void stop() {
        server.stop(0);
        System.out.println("Сервер остановлен");
    }
}