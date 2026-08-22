package ru.practicum.moviehub;

import ru.practicum.moviehub.api.MovieValidationException;
import ru.practicum.moviehub.http.MoviesServer;
import ru.practicum.moviehub.store.MoviesStore;

public class MovieHubApp {
    private static MoviesStore moviesStore;

    public static void main(String[] args) throws MovieValidationException {
        moviesStore = new MoviesStore();
        moviesStore.addMovie("Джентльмены", 2019);
        moviesStore.addMovie("Области тьмы", 2011);
        moviesStore.addMovie("Джокер", 2019);
        final MoviesServer server = new MoviesServer(moviesStore, 8080);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
    }
}