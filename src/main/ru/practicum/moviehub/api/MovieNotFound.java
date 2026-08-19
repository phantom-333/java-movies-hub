package ru.practicum.moviehub.api;

public class MovieNotFound extends Exception {
    public MovieNotFound(String message) {
        super(message);
    }
}
