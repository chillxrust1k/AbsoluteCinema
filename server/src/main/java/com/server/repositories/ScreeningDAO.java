package com.server.repositories;

import com.server.config.SessionConfig;
import com.server.interfaces.DAO;
import com.server.model.entities.Screening;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.time.LocalDateTime;
import java.util.List;

public class ScreeningDAO implements DAO<Screening> {
    private final SessionFactory sessionFactory;

    public ScreeningDAO() {
        this.sessionFactory = SessionConfig.getInstance().getSessionFactory();
    }

    @Override
    public void save(Screening obj) {
        executeTransaction(sessionFactory, Session::persist, obj);
    }

    @Override
    public void update(Screening obj) {
        executeTransaction(sessionFactory, Session::merge, obj);
    }

    @Override
    public void delete(Screening obj) {
        executeTransaction(sessionFactory, (session, screening) ->
                session.remove(session.contains(screening) ? screening : session.merge(screening)), obj);
    }

    @Override
    public Screening findById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Screening.class, id);
        }
    }

    @Override
    public List<Screening> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from Screening s order by s.startTime", Screening.class).getResultList();
        }
    }

    public List<Screening> findUpcoming(LocalDateTime from) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "from Screening s where s.startTime >= :from order by s.startTime", Screening.class)
                    .setParameter("from", from)
                    .getResultList();
        }
    }

    public long countByMovie(int movieId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "select count(s) from Screening s where s.movie.id = :mid", Long.class)
                    .setParameter("mid", movieId)
                    .getSingleResult();
        }
    }
}
