package com.cafe.repository;

import com.cafe.model.Food;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class FoodRepository {
    private final SessionFactory sessionFactory;
    
    public FoodRepository() {
        this.sessionFactory = com.cafe.config.HibernateUtil.getSessionFactory();
    }
    
    public Food save(Food food) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.persist(food);
            transaction.commit();
            return food;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error saving food", e);
        } finally {
            session.close();
        }
    }
    
    public Food update(Food food) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.merge(food);
            transaction.commit();
            return food;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error updating food", e);
        } finally {
            session.close();
        }
    }
    
    public void delete(Long id) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            Food food = session.get(Food.class, id);
            if (food != null) {
                session.remove(food);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error deleting food", e);
        } finally {
            session.close();
        }
    }
    
    public Optional<Food> findById(Long id) {
        Session session = sessionFactory.openSession();
        try {
            Food food = session.get(Food.class, id);
            return Optional.ofNullable(food);
        } finally {
            session.close();
        }
    }
    
    public List<Food> findAll() {
        Session session = sessionFactory.openSession();
        try {
            Query<Food> query = session.createQuery("FROM Food ORDER BY name", Food.class);
            return query.list();
        } finally {
            session.close();
        }
    }

    public long count() {
        Session session = sessionFactory.openSession();
        try {
            Query<Long> q = session.createQuery("SELECT COUNT(f) FROM Food f", Long.class);
            Long c = q.uniqueResult();
            return c != null ? c : 0L;
        } finally {
            session.close();
        }
    }

    @SuppressWarnings("unchecked")
    public List<String> findDistinctCategories() {
        Session session = sessionFactory.openSession();
        try {
            Query<String> q = session.createQuery("SELECT DISTINCT f.category FROM Food f ORDER BY f.category", String.class);
            return q.list();
        } finally {
            session.close();
        }
    }
}
