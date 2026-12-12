package com.server.repositories;

import com.server.config.SessionConfig;
import com.server.interfaces.DAO;
import com.server.model.entities.Seat;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;

public class SeatDAO implements DAO<Seat> {
    private final SessionFactory sessionFactory;

    public SeatDAO() {
        this.sessionFactory = SessionConfig.getInstance().getSessionFactory();
    }

    @Override
    public void save(Seat obj) {
        executeTransaction(sessionFactory, Session::persist, obj);
    }

    @Override
    public void update(Seat obj) {
        executeTransaction(sessionFactory, Session::merge, obj);
    }

    @Override
    public void delete(Seat obj) {
        executeTransaction(sessionFactory, (session, seat) ->
                session.remove(session.contains(seat) ? seat : session.merge(seat)), obj);
    }

    @Override
    public Seat findById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Seat.class, id);
        }
    }

    @Override
    public List<Seat> findAll() {
        try (Session session = sessionFactory.openSession()) {
            CriteriaBuilder criteriaBuilder = session.getCriteriaBuilder();
            CriteriaQuery<Seat> criteriaQuery = criteriaBuilder.createQuery(Seat.class);
            Root<Seat> root = criteriaQuery.from(Seat.class);
            criteriaQuery.select(root);
            Query<Seat> query = session.createQuery(criteriaQuery);
            return query.getResultList();
        }
    }

    public long count() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("select count(s) from Seat s", Long.class).getSingleResult();
        }
    }

    public List<Seat> findAllOrdered() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from Seat s order by s.rowNum, s.seatNum", Seat.class).getResultList();
        }
    }
}
