package com.server.services;

import com.server.dto.SeatMap;
import com.server.exceptions.ResponseException;
import com.server.model.entities.Screening;
import com.server.model.entities.Ticket;
import com.server.model.entities.User;
import com.server.repositories.ScreeningDAO;
import com.server.repositories.SeatDAO;
import com.server.repositories.TicketDAO;
import com.server.security.Roles;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;

public class TicketService {
    static final int MAX_SEATS_PER_ORDER = 10;

    private final TicketDAO ticketDAO = new TicketDAO();
    private final ScreeningDAO screeningDAO = new ScreeningDAO();
    private final SeatDAO seatDAO = new SeatDAO();

    public SeatMap seatMap(int screeningId) {
        Screening screening = screeningDAO.findById(screeningId);
        if (screening == null) {
            throw new ResponseException("Сеанс не найден");
        }
        return new SeatMap(screening, seatDAO.findAllOrdered(), ticketDAO.findTakenSeatIds(screeningId));
    }

    public List<Ticket> buy(Integer screeningId, List<Integer> seatIds, User buyer) {
        if (screeningId == null || seatIds == null || seatIds.isEmpty()) {
            throw new ResponseException("Выберите хотя бы одно место");
        }
        List<Integer> unique = List.copyOf(new LinkedHashSet<>(seatIds));
        if (unique.size() > MAX_SEATS_PER_ORDER) {
            throw new ResponseException("Не больше " + MAX_SEATS_PER_ORDER + " мест за один заказ");
        }
        Screening screening = screeningDAO.findById(screeningId);
        if (screening == null) {
            throw new ResponseException("Сеанс не найден");
        }
        if (screening.getStartTime().isBefore(LocalDateTime.now())) {
            throw new ResponseException("Сеанс уже начался");
        }
        return ticketDAO.purchase(screeningId, unique, buyer.getId());
    }

    public List<Ticket> ticketsOf(User user) {
        return ticketDAO.findByUser(user.getId());
    }

    public void cancel(int ticketId, User actor) {
        Ticket ticket = ticketDAO.findById(ticketId);
        if (ticket == null) {
            throw new ResponseException("Билет не найден");
        }
        boolean owner = ticket.getUser().getId().equals(actor.getId());
        if (!owner && !Roles.isAdmin(actor)) {
            throw new ResponseException("Это не ваш билет");
        }
        if (ticket.getScreening().getStartTime().isBefore(LocalDateTime.now())) {
            throw new ResponseException("Нельзя вернуть билет на прошедший сеанс");
        }
        ticketDAO.delete(ticket);
    }

    public void deleteAllOf(User user) {
        ticketDAO.deleteByUser(user.getId());
    }
}
