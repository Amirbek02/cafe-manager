package com.cafe.repository;

import com.cafe.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class UserRepository {
    private final SessionFactory sessionFactory;
    
    public UserRepository() {
        this.sessionFactory = com.cafe.config.HibernateUtil.getSessionFactory();
    }
    
    public User save(User user) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();
            return user;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error saving user", e);
        } finally {
            session.close();
        }
    }

    public User update(User user) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            User merged = session.merge(user);
            transaction.commit();
            return merged;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error updating user", e);
        } finally {
            session.close();
        }
    }
    
    public Optional<User> findByEmail(String email) {
        Session session = sessionFactory.openSession();
        try {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", email);
            User user = query.uniqueResult();
            return Optional.ofNullable(user);
        } finally {
            session.close();
        }
    }
    
    public Optional<User> findById(Long id) {
        Session session = sessionFactory.openSession();
        try {
            User user = session.get(User.class, id);
            return Optional.ofNullable(user);
        } finally {
            session.close();
        }
    }
    
    public List<User> findAll() {
        Session session = sessionFactory.openSession();
        try {
            Query<User> query = session.createQuery("FROM User", User.class);
            return query.list();
        } finally {
            session.close();
        }
    }
    
    public boolean existsByEmail(String email) {
        Session session = sessionFactory.openSession();
        try {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM User WHERE email = :email", Long.class);
            query.setParameter("email", email);
            Long count = query.uniqueResult();
            return count != null && count > 0;
        } finally {
            session.close();
        }
    }

    public boolean existsByEmailExcludingId(String email, Long excludeUserId) {
        Session session = sessionFactory.openSession();
        try {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM User WHERE email = :email AND id <> :excludeId", Long.class);
            query.setParameter("email", email);
            query.setParameter("excludeId", excludeUserId);
            Long count = query.uniqueResult();
            return count != null && count > 0;
        } finally {
            session.close();
        }
    }

    public long count() {
        Session session = sessionFactory.openSession();
        try {
            Query<Long> q = session.createQuery("SELECT COUNT(u) FROM User u", Long.class);
            Long c = q.uniqueResult();
            return c != null ? c : 0L;
        } finally {
            session.close();
        }
    }
}
