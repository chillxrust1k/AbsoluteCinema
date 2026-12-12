package com.server.controllers;

import com.server.dto.TicketPurchase;
import com.server.model.entities.Movie;
import com.server.model.entities.Screening;
import com.server.network.ClientSession;
import com.server.network.Request;
import com.server.network.Response;
import com.server.serializer.Deserializer;
import com.server.serializer.Serializer;
import com.server.services.MovieService;
import com.server.services.ScreeningService;
import com.server.services.TicketService;

import static com.server.controllers.UserController.requireAdmin;
import static com.server.controllers.UserController.requireAuthenticated;

/**
 * Фильмы, сеансы, места и билеты.
 */
public class CinemaController {
    private final MovieService movieService = new MovieService();
    private final ScreeningService screeningService = new ScreeningService();
    private final TicketService ticketService = new TicketService();
    private final Deserializer deserializer = new Deserializer();

    // ---------- Фильмы ----------

    public Response getAllMovies(ClientSession session) {
        requireAuthenticated(session);
        return ok("Фильмы", movieService.findAllEntities());
    }

    public Response createMovie(Request request, ClientSession session) {
        requireAdmin(session);
        return ok("Фильм добавлен", movieService.create(deserializer.read(request, Movie.class)));
    }

    public Response updateMovie(Request request, ClientSession session) {
        requireAdmin(session);
        return ok("Фильм обновлён", movieService.update(deserializer.read(request, Movie.class)));
    }

    public Response deleteMovie(Request request, ClientSession session) {
        requireAdmin(session);
        movieService.delete(readId(request));
        return ok("Фильм удалён", null);
    }

    // ---------- Сеансы ----------

    /** Пользователь видит только будущие сеансы, администратор — все. */
    public Response getAllScreenings(ClientSession session) {
        requireAuthenticated(session);
        return ok("Сеансы", session.isAdmin()
                ? screeningService.findAllEntities()
                : screeningService.findUpcoming());
    }

    public Response createScreening(Request request, ClientSession session) {
        requireAdmin(session);
        return ok("Сеанс добавлен", screeningService.create(deserializer.read(request, Screening.class)));
    }

    public Response updateScreening(Request request, ClientSession session) {
        requireAdmin(session);
        return ok("Сеанс обновлён", screeningService.update(deserializer.read(request, Screening.class)));
    }

    public Response deleteScreening(Request request, ClientSession session) {
        requireAdmin(session);
        screeningService.delete(readId(request));
        return ok("Сеанс удалён", null);
    }

    // ---------- Места и билеты ----------

    public Response getSeatsForScreening(Request request, ClientSession session) {
        requireAuthenticated(session);
        return ok("Схема зала", ticketService.seatMap(readId(request)));
    }

    public Response buyTickets(Request request, ClientSession session) {
        requireAuthenticated(session);
        TicketPurchase purchase = deserializer.read(request, TicketPurchase.class);
        if (purchase == null) {
            return new Response(false, "Пустой заказ", null);
        }
        return ok("Билеты куплены",
                ticketService.buy(purchase.getScreeningId(), purchase.getSeatIds(), session.getUser()));
    }

    public Response getMyTickets(ClientSession session) {
        requireAuthenticated(session);
        return ok("Мои билеты", ticketService.ticketsOf(session.getUser()));
    }

    public Response cancelTicket(Request request, ClientSession session) {
        requireAuthenticated(session);
        ticketService.cancel(readId(request), session.getUser());
        return ok("Билет возвращён", null);
    }

    private int readId(Request request) {
        Integer id = deserializer.read(request, Integer.class);
        if (id == null) {
            throw new IllegalArgumentException("Не указан идентификатор");
        }
        return id;
    }

    private static Response ok(String message, Object data) {
        return new Response(true, message, data == null ? null : Serializer.toJson(data));
    }
}
