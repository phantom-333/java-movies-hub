package ru.practicum.moviehub.api;

public class RequestFormatError extends Exception {
    public RequestFormatError(String message) {
        super(message);
    }
}
