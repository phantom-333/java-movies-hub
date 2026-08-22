package ru.practicum.moviehub.store;

import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.api.MovieValidationException;
import ru.practicum.moviehub.model.Movie;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MoviesStore {
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int FIRST_MOVIE_YEAR = 1888;
    private static final int MAX_MOVIE_YEAR_FROM_NOW = 1;
    private ErrorResponse errorResponse;
    private HashMap<Integer, Movie> movies;

    public MoviesStore() {
        movies = new HashMap<>();
    }

    public void addMovie(String title, int year) throws MovieValidationException {
        errorResponse = null;
        ArrayList<String> details = new ArrayList<>();
        if (title.isBlank()) {
            details.add("Название фильма не должно быть пустым");
        } else if (MAX_TITLE_LENGTH <= title.length()) {
            details.add("Название фильма должно быть не длиннее " + MAX_TITLE_LENGTH + " символов");
        }
        int maxYearRelease = LocalDate.now().getYear() + MAX_MOVIE_YEAR_FROM_NOW;
        if (FIRST_MOVIE_YEAR > year) {
            details.add("Год выпуска фильма не может быть ранее " + FIRST_MOVIE_YEAR + " года");
        } else if (maxYearRelease < year) {
            details.add("Год выпуска фильма не должен быть позднее " + maxYearRelease + " года");
        }
        if (!details.isEmpty()) {
            errorResponse = new ErrorResponse("Ошибка валидации", List.copyOf(details));
            throw new MovieValidationException("Ошибка валидации");
        }
        Movie newMovie = new Movie(title, year);
        movies.put(newMovie.hashCode(), newMovie);
    }

    public void addMovie(Movie newMovie) throws MovieValidationException {
        addMovie(newMovie.getTitle(), newMovie.getYear());
    }

    public List<Movie> getMoviesByYear(int year) {
        return movies.values().stream()
                .filter(movie -> movie.getYear() == year)
                .collect(Collectors.toList());
    }

    public List<Movie> getAllMovies() {
        return List.copyOf(movies.values());
    }

    public Map.Entry<Integer, Movie> getEntry(int id) {
        return movies.entrySet().stream().filter(entry -> entry.getKey() == id).findFirst().get();
    }

    public Optional<ErrorResponse> getErrorResponse() {
        return Optional.ofNullable(errorResponse);
    }

    public void clear() {
        movies.clear();
    }

    public Optional<Movie> getMovieById(int id) {
        return Optional.ofNullable(movies.get(id));
    }

    public boolean deleteMovieById(int id) {
        return movies.remove(id) != null;
    }

}