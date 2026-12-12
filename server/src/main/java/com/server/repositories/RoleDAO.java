package com.server.repositories;

import com.server.config.SessionConfig;
import com.server.interfaces.DAO;
import com.server.model.entities.Role;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;

public class RoleDAO implements DAO<Role> {
    private final SessionFactory sessionFactory;

    public RoleDAO() {
        this.sessionFactory = SessionConfig.getInstance().getSessionFactory();
    }

    @Override
    public void save(Role obj) {
        executeTransaction(sessionFactory, Session::persist, obj);
    }

    @Override
    public void update(Role obj) {
        executeTransaction(sessionFactory, Session::merge, obj);
    }

    @Override
    public void delete(Role obj) {
        executeTransaction(sessionFactory, (session, role) ->
                session.remove(session.contains(role) ? role : session.merge(role)), obj);
    }

    @Override
    public Role findById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Role.class, id);
        }
    }

    @Override
    public List<Role> findAll() {
        try (Session session = sessionFactory.openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Role> cq = cb.createQuery(Role.class);
            Root<Role> root = cq.from(Role.class);
            cq.select(root);
            return session.createQuery(cq).getResultList();
        }
    }

    public Role findByRoleName(String roleName) {
        try (Session session = sessionFactory.openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Role> cq = cb.createQuery(Role.class);
            Root<Role> root = cq.from(Role.class);
            cq.select(root).where(cb.equal(root.get("role_name"), roleName)); // Исправлено: "name" на "roleName"
            return session.createQuery(cq).uniqueResultOptional().orElse(null);
        }
    }
}
