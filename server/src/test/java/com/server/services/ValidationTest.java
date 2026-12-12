package com.server.services;

import com.server.exceptions.ResponseException;
import com.server.model.entities.Movie;
import com.server.model.entities.Screening;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    private static Movie movie(String title, int duration, int year, String rating) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setDurationMinutes(duration);
        movie.setReleaseYear(year);
        movie.setRating(rating == null ? null : new BigDecimal(rating));
        return movie;
    }

    @Test
    void validMovieIsAccepted() {
        assertDoesNotThrow(() -> MovieService.validate(movie("Матрица", 136, 1999, "8.7")));
        assertDoesNotThrow(() -> MovieService.validate(movie("Без рейтинга", 90, 2020, null)));
    }

    @Test
    void invalidMoviesAreRejected() {
        assertThrows(ResponseException.class, () -> MovieService.validate(movie(" ", 100, 2000, "5")));
        assertThrows(ResponseException.class, () -> MovieService.validate(movie("A", 0, 2000, "5")));
        assertThrows(ResponseException.class, () -> MovieService.validate(movie("A", 100, 1500, "5")));
        assertThrows(ResponseException.class, () -> MovieService.validate(movie("A", 100, 2000, "11")));
    }

    @Test
    void screeningNeedsTimeAndPositivePrice() {
        Screening screening = new Screening();
        assertThrows(ResponseException.class, () -> ScreeningService.validate(screening));

        screening.setStartTime(LocalDateTime.now().plusDays(1));
        screening.setBasePrice(BigDecimal.ZERO);
        assertThrows(ResponseException.class, () -> ScreeningService.validate(screening));

        screening.setBasePrice(new BigDecimal("9.50"));
        assertDoesNotThrow(() -> ScreeningService.validate(screening));
    }
}
