package ru.practicum.moviehub.api;

import java.util.ArrayList;
import java.util.List;

public class ErrorResponse {
    protected String error;
    protected List<String> details;

    public ErrorResponse(String error) {
        details = new ArrayList<>();
        this.error = error;
    }

    public ErrorResponse(String error, List<String> details) {
        this.error = error;
        this.details = details;
    }

    public String getError() {
        return error;
    }

    public List<String> getDetails() {
        return List.copyOf(details);
    }

    public void setError(String error) {
        this.error = error;
    }

    public void addDetails(String value) {
        details.add(value);
    }

    @Override
    public String toString() {
        return error + "\n" + details;
    }
}