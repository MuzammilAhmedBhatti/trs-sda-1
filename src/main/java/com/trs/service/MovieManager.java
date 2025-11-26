package com.trs.service;

import com.trs.dao.MovieDAO;
import com.trs.model.Movie;

import java.util.List;

public class MovieManager {
    private MovieDAO movieDAO;

    public MovieManager() {
        this.movieDAO = new MovieDAO();
    }

    public boolean addMovie(String title, String genre, int duration, String rating, String description) {
        Movie movie = new Movie(title, genre, duration, rating, description);
        return movieDAO.addMovie(movie);
    }

    public List<Movie> getAllMovies() {
        return movieDAO.getAllMovies();
    }

    public boolean updateMovie(int movieId, String title, String genre, int duration, String rating,
            String description) {
        Movie movie = new Movie(movieId, title, genre, duration, rating, description);
        return movieDAO.updateMovie(movie);
    }

    public boolean deleteMovie(int movieId) {
        return movieDAO.deleteMovie(movieId);
    }
}
