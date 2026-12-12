package com.server.repositories;

import com.server.config.SessionConfig;
import com.server.exceptions.ResponseException;
import com.server.interfaces.DAO;
import com.server.model.entities.Screening;
import com.server.model.entities.Seat;
import com.server.model.entities.Ticket;
import com.server.model.entities.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class TicketDAO implements DAO<Ticket> {
    private final SessionFactory sessionFactory;

    public TicketDAO() {
        this.sessionFactory = SessionConfig.getInstance().getSessionFactory();
    }

    @Override
    public void save(Ticket obj) {
        executeTransaction(sessionFactory, Session::persist, obj);
    }

    @Override
    public void update(Ticket obj) {
        executeTransaction(sessionFactory, Session::merge, obj);
    }

    @Override
    public void delete(Ticket obj) {
        executeTransaction(sessionFactory, (session, ticket) ->
                session.remove(session.contains(ticket) ? ticket : session.merge(ticket)), obj);
    }

    @Override
    public Ticket findById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Ticket.class, id);
        }
    }

    @Override
    public List<Ticket> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from Ticket", Ticket.class).getResultList();
        }
    }

    public List<Integer> findTakenSeatIds(int screeningId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "select t.seat.id from Ticket t where t.screening.id = :sid", Integer.class)
                    .setParameter("sid", screeningId)
                    .getResultList();
        }
    }

    public long countByScreening(int screeningId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "select count(t) from Ticket t where t.screening.id = :sid", Long.class)
                    .setParameter("sid", screeningId)
                    .getSingleResult();
        }
    }

    public List<Ticket> findByUser(int userId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from Ticket t where t.user.id = :uid order by t.screening.startTime", Ticket.class)
                    .setParameter("uid", userId)
                    .getResultList();
        }
    }

    public void deleteByUser(int userId) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.createMutationQuery("delete from Ticket t where t.user.id = :uid")
                    .setParameter("uid", userId)
                    .executeUpdate();
            tx.commit();
        }
    }

    /**
     * Покупка нескольких мест одной транзакцией: либо все билеты, либо ни одного.
     * Занятость проверяется под блокировкой строк, а уникальный индекс
     * (screening_id, seat_id) страхует от гонки двух покупателей.
     */
    public List<Ticket> purchase(int screeningId, List<Integer> seatIds, int userId) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            Screening screening = session.get(Screening.class, screeningId);
            if (screening == null) {
                throw new ResponseException("Сеанс не найден");
            }
            User user = session.get(User.class, userId);

            List<Integer> taken = session.createQuery(
                            "select t.seat.id from Ticket t where t.screening.id = :sid and t.seat.id in :ids",
                            Integer.class)
                    .setParameter("sid", screeningId)
                    .setParameter("ids", seatIds)
                    .getResultList();
            if (!taken.isEmpty()) {
                throw new ResponseException("Часть мест уже занята, обновите схему зала");
            }

            List<Ticket> tickets = new ArrayList<>();
            for (Integer seatId : seatIds) {
                Seat seat = session.get(Seat.class, seatId);
                if (seat == null) {
                    throw new ResponseException("Место не найдено: " + seatId);
                }
                Ticket ticket = new Ticket();
                ticket.setScreening(screening);
                ticket.setSeat(seat);
                ticket.setUser(user);
                ticket.setFinalPrice(screening.getBasePrice());
                session.persist(ticket);
                tickets.add(ticket);
            }
            tx.commit();
            return tickets;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            if (e instanceof ResponseException) {
                throw e;
            }
            throw new ResponseException("Не удалось купить билеты: места могли занять только что");
        }
    }
}
