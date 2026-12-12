package com.server.services;

import com.server.exceptions.ResponseException;
import com.server.interfaces.Service;
import com.server.model.entities.Movie;
import com.server.model.entities.Screening;
import com.server.repositories.MovieDAO;
import com.server.repositories.ScreeningDAO;
import com.server.repositories.TicketDAO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ScreeningService implements Service<Screening> {
    private final ScreeningDAO screeningDAO = new ScreeningDAO();
    private final MovieDAO movieDAO = new MovieDAO();
    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    public Screening findEntity(int id) {
        return screeningDAO.findById(id);
    }

    @Override
    public void saveEntity(Screening screening) {
        screeningDAO.save(screening);
    }

    @Override
    public void deleteEntity(Screening screening) {
        screeningDAO.delete(screening);
    }

    @Override
    public void updateEntity(Screening screening) {
        screeningDAO.update(screening);
    }

    @Override
    public List<Screening> findAllEntities() {
        return screeningDAO.findAll();
    }

    public List<Screening> findUpcoming() {
        return screeningDAO.findUpcoming(LocalDateTime.now());
    }

    public Screening create(Screening screening) {
        screening.setMovie(resolveMovie(screening));
        validate(screening);
        screening.setId(null);
        screeningDAO.save(screening);
        return screening;
    }

    public Screening update(Screening screening) {
        if (screening == null || screening.getId() == null || screeningDAO.findById(screening.getId()) == null) {
            throw new ResponseException("Сеанс не найден");
        }
        screening.setMovie(resolveMovie(screening));
        validate(screening);
        screeningDAO.update(screening);
        return screening;
    }

    public void delete(int screeningId) {
        Screening screening = screeningDAO.findById(screeningId);
        if (screening == null) {
            throw new ResponseException("Сеанс не найден");
        }
        if (ticketDAO.countByScreening(screeningId) > 0) {
            throw new ResponseException("На сеанс уже проданы билеты, удалить нельзя");
        }
        screeningDAO.delete(screening);
    }

    private Movie resolveMovie(Screening screening) {
        if (screening == null || screening.getMovie() == null || screening.getMovie().getId() == null) {
            throw new ResponseException("Выберите фильм");
        }
        Movie movie = movieDAO.findById(screening.getMovie().getId());
        if (movie == null) {
            throw new ResponseException("Фильм не найден");
        }
        return movie;
    }

    static void validate(Screening screening) {
        if (screening.getStartTime() == null) {
            throw new ResponseException("Укажите дату и время сеанса");
        }
        BigDecimal price = screening.getBasePrice();
        if (price == null || price.signum() <= 0) {
            throw new ResponseException("Цена должна быть больше нуля");
        }
    }
}
