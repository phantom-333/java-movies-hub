package ru.practicum.moviehub;

import ru.practicum.moviehub.http.MoviesServer;
import ru.practicum.moviehub.store.MoviesStore;

public class MovieHubApp {
    private static MoviesStore moviesStore;

    public static void main(String[] args) {
        moviesStore = new MoviesStore();
        final MoviesServer server = new MoviesServer(moviesStore, 8080);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
    }
}