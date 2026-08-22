package ru.practicum.moviehub.http;
import ru.practicum.moviehub.model.Movie;

public class ResponsePost {
    public int id;
    public Movie movie;

    public ResponsePost(int id, Movie movie) {
        this.id = id;
        this.movie = movie;
    }
}