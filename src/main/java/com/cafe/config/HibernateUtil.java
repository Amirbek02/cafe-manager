package com.cafe.config;

import com.cafe.model.Food;
import com.cafe.model.Rating;
import com.cafe.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.service.ServiceRegistry;

import java.io.InputStream;
import java.util.Properties;

public class HibernateUtil {
    private static SessionFactory sessionFactory;
    
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration configuration = new Configuration();
                
                // Load properties from application.properties
                Properties settings = loadProperties();
                
                // Hibernate settings
                configuration.setProperty(Environment.DRIVER, settings.getProperty("db.driver"));
                configuration.setProperty(Environment.URL, settings.getProperty("db.url"));
                configuration.setProperty(Environment.USER, settings.getProperty("db.username"));
                configuration.setProperty(Environment.PASS, settings.getProperty("db.password"));
                configuration.setProperty(Environment.DIALECT, settings.getProperty("hibernate.dialect"));
                configuration.setProperty(Environment.HBM2DDL_AUTO, settings.getProperty("hibernate.hbm2ddl.auto"));
                configuration.setProperty(Environment.SHOW_SQL, settings.getProperty("hibernate.show_sql"));
                configuration.setProperty(Environment.FORMAT_SQL, settings.getProperty("hibernate.format_sql"));
                
                // Add annotated classes
                configuration.addAnnotatedClass(User.class);
                configuration.addAnnotatedClass(Food.class);
                configuration.addAnnotatedClass(Rating.class);
                
                ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                        .applySettings(configuration.getProperties())
                        .build();
                
                sessionFactory = configuration.buildSessionFactory(serviceRegistry);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to create Hibernate SessionFactory", e);
            }
        }
        return sessionFactory;
    }
    
    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = HibernateUtil.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find application.properties");
            }
            properties.load(input);
        } catch (Exception e) {
            throw new RuntimeException("Error loading application.properties", e);
        }
        return properties;
    }
    
    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
