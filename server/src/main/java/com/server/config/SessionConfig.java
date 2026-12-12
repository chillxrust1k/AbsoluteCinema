package com.server.config;

import lombok.Getter;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Единая фабрика сессий Hibernate.
 * Сущности перечислены в hibernate.cfg.xml, а параметры подключения
 * берутся из переменных окружения, чтобы пароль не попадал в репозиторий.
 */
@Getter
public class SessionConfig {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/cinema?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf8";
    private static final String DEFAULT_USER = "root";

    private static SessionConfig sessionConfig;

    private final SessionFactory sessionFactory;

    private SessionConfig() {
        Configuration configuration = new Configuration().configure();
        configuration.setProperty("hibernate.connection.url", env("DB_URL", DEFAULT_URL));
        configuration.setProperty("hibernate.connection.username", env("DB_USER", DEFAULT_USER));
        configuration.setProperty("hibernate.connection.password", env("DB_PASSWORD", ""));
        sessionFactory = configuration.buildSessionFactory();
    }

    public static synchronized SessionConfig getInstance() {
        if (sessionConfig == null) {
            sessionConfig = new SessionConfig();
        }
        return sessionConfig;
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
