package com.cafe.repository;

import com.cafe.model.Rating;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class RatingRepository {
    private final SessionFactory sessionFactory = com.cafe.config.HibernateUtil.getSessionFactory();

    public Rating save(Rating rating) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            if (rating.getId() == null) {
                session.persist(rating);
            } else {
                session.merge(rating);
            }
            tx.commit();
            return rating;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Error saving rating", e);
        } finally {
            session.close();
        }
    }

    public Optional<Rating> findByUserAndFood(Long userId, Long foodId) {
        Session session = sessionFactory.openSession();
        try {
            Query<Rating> q = session.createQuery(
                "FROM Rating r WHERE r.user.id = :uid AND r.food.id = :fid", Rating.class);
            q.setParameter("uid", userId);
            q.setParameter("fid", foodId);
            return Optional.ofNullable(q.uniqueResult());
        } finally {
            session.close();
        }
    }

    public List<Rating> findByFoodId(Long foodId) {
        Session session = sessionFactory.openSession();
        try {
            Query<Rating> q = session.createQuery(
                "SELECT DISTINCT r FROM Rating r LEFT JOIN FETCH r.user WHERE r.food.id = :fid ORDER BY r.createdAt DESC", Rating.class);
            q.setParameter("fid", foodId);
            return q.list();
        } finally {
            session.close();
        }
    }

    public Double getAverageScoreByFoodId(Long foodId) {
        Session session = sessionFactory.openSession();
        try {
            Query<Double> q = session.createQuery(
                "SELECT AVG(r.score) FROM Rating r WHERE r.food.id = :fid", Double.class);
            q.setParameter("fid", foodId);
            Double avg = q.uniqueResult();
            return avg != null ? avg : 0.0;
        } finally {
            session.close();
        }
    }

    public long countByFoodId(Long foodId) {
        Session session = sessionFactory.openSession();
        try {
            Query<Long> q = session.createQuery(
                "SELECT COUNT(r) FROM Rating r WHERE r.food.id = :fid", Long.class);
            q.setParameter("fid", foodId);
            Long c = q.uniqueResult();
            return c != null ? c : 0L;
        } finally {
            session.close();
        }
    }

    public List<Rating> findByUserId(Long userId) {
        Session session = sessionFactory.openSession();
        try {
            Query<Rating> q = session.createQuery(
                "SELECT DISTINCT r FROM Rating r LEFT JOIN FETCH r.food WHERE r.user.id = :uid ORDER BY r.createdAt DESC", Rating.class);
            q.setParameter("uid", userId);
            return q.list();
        } finally {
            session.close();
        }
    }

    public List<Rating> findRecent(int limit) {
        Session session = sessionFactory.openSession();
        try {
            Query<Rating> q = session.createQuery(
                "SELECT DISTINCT r FROM Rating r LEFT JOIN FETCH r.user LEFT JOIN FETCH r.food ORDER BY r.createdAt DESC", Rating.class);
            q.setMaxResults(limit);
            return q.list();
        } finally {
            session.close();
        }
    }

    public long countAll() {
        Session session = sessionFactory.openSession();
        try {
            Query<Long> q = session.createQuery("SELECT COUNT(r) FROM Rating r", Long.class);
            Long c = q.uniqueResult();
            return c != null ? c : 0L;
        } finally {
            session.close();
        }
    }

    public Double getGlobalAverageScore() {
        Session session = sessionFactory.openSession();
        try {
            Query<Double> q = session.createQuery("SELECT AVG(r.score) FROM Rating r", Double.class);
            Double avg = q.uniqueResult();
            return avg != null ? avg : 0.0;
        } finally {
            session.close();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> countByFoodName() {
        Session session = sessionFactory.openSession();
        try {
            Query<Object[]> q = session.createQuery(
                "SELECT r.food.name, COUNT(r) FROM Rating r GROUP BY r.food.name ORDER BY COUNT(r) DESC");
            q.setMaxResults(10);
            return q.list();
        } finally {
            session.close();
        }
    }

    public long countByScore(int score) {
        Session session = sessionFactory.openSession();
        try {
            Query<Long> q = session.createQuery("SELECT COUNT(r) FROM Rating r WHERE r.score = :s", Long.class);
            q.setParameter("s", score);
            Long c = q.uniqueResult();
            return c != null ? c : 0L;
        } finally {
            session.close();
        }
    }
}
