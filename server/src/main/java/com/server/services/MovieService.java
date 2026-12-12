package com.server.services;

import com.server.exceptions.ResponseException;
import com.server.interfaces.Service;
import com.server.model.entities.Movie;
import com.server.repositories.MovieDAO;
import com.server.repositories.ScreeningDAO;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;

public class MovieService implements Service<Movie> {
    private final MovieDAO movieDAO = new MovieDAO();
    private final ScreeningDAO screeningDAO = new ScreeningDAO();

    @Override
    public Movie findEntity(int id) {
        return movieDAO.findById(id);
    }

    @Override
    public void saveEntity(Movie movie) {
        movieDAO.save(movie);
    }

    @Override
    public void deleteEntity(Movie movie) {
        movieDAO.delete(movie);
    }

    @Override
    public void updateEntity(Movie movie) {
        movieDAO.update(movie);
    }

    @Override
    public List<Movie> findAllEntities() {
        return movieDAO.findAll();
    }

    public Movie create(Movie movie) {
        validate(movie);
        movie.setId(null);
        movieDAO.save(movie);
        return movie;
    }

    public Movie update(Movie movie) {
        if (movie == null || movie.getId() == null || movieDAO.findById(movie.getId()) == null) {
            throw new ResponseException("Фильм не найден");
        }
        validate(movie);
        movieDAO.update(movie);
        return movie;
    }

    public void delete(int movieId) {
        Movie movie = movieDAO.findById(movieId);
        if (movie == null) {
            throw new ResponseException("Фильм не найден");
        }
        if (screeningDAO.countByMovie(movieId) > 0) {
            throw new ResponseException("Сначала удалите сеансы этого фильма");
        }
        movieDAO.delete(movie);
    }

    static void validate(Movie movie) {
        if (movie == null || movie.getTitle() == null || movie.getTitle().isBlank()) {
            throw new ResponseException("Укажите название фильма");
        }
        if (movie.getDurationMinutes() <= 0 || movie.getDurationMinutes() > 600) {
            throw new ResponseException("Длительность должна быть от 1 до 600 минут");
        }
        int year = movie.getReleaseYear();
        if (year < 1888 || year > Year.now().getValue() + 5) {
            throw new ResponseException("Некорректный год выпуска");
        }
        BigDecimal rating = movie.getRating();
        if (rating != null && (rating.compareTo(BigDecimal.ZERO) < 0 || rating.compareTo(BigDecimal.TEN) > 0)) {
            throw new ResponseException("Рейтинг должен быть от 0 до 10");
        }
    }
}
