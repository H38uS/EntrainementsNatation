package com.mosioj.entrainements.utils.db;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.function.Function;

public final class JdbcUtil {

    private static final NamedParameterJdbcTemplate JDBC;

    static {
        try {
            JDBC = new NamedParameterJdbcTemplate(resolveDataSource());
        } catch (Exception e) {
            throw new ExceptionInInitializerError(
                    "Impossible d'initialiser le DataSource : " + e.getMessage());
        }
    }

    private JdbcUtil() {
    }

    public static NamedParameterJdbcTemplate getJdbc() {
        return JDBC;
    }

    /**
     * 1) JNDI Tomcat (prod / tomcat:run)
     * 2) Propriétés système (-Ddb.url=...)
     * 3) Fichier classpath jdbc.properties (tests)
     */
    private static DataSource resolveDataSource() {
        // 1. JNDI
        try {
            Context ctx = new InitialContext();
            DataSource ds = (DataSource) ctx.lookup("java:comp/env/jdbc/web-db");
            if (ds != null) {
                return ds;
            }
        } catch (Exception ignored) {
            // Pas de JNDI (cas des tests unitaires)
        }

        // 2 + 3. Propriétés
        Properties props = loadJdbcProperties();
        String url = firstNonBlank(
                System.getProperty("db.url"),
                props.getProperty("db.url"));
        String username = firstNonBlank(
                System.getProperty("db.username"),
                props.getProperty("db.username"));
        String password = firstNonBlank(
                System.getProperty("db.password"),
                props.getProperty("db.password"));

        if (url == null || url.isBlank()) {
            throw new IllegalStateException(
                    "Aucun DataSource JNDI (jdbc/web-db) et aucune propriété db.url. " +
                            "Pour les tests, crée src/test/resources/jdbc.properties " +
                            "ou passe -Ddb.url=... -Ddb.username=... -Ddb.password=...");
        }

        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password != null ? password : "");
        return ds;
    }

    private static Properties loadJdbcProperties() {
        Properties props = new Properties();
        try (InputStream in = JdbcUtil.class.getClassLoader()
                .getResourceAsStream("jdbc.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignored) {
            // fichier optionnel
        }
        return props;
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        if (b != null && !b.isBlank()) {
            return b;
        }
        return null;
    }

    public static <T> void doInTransaction(Function<NamedParameterJdbcTemplate, T> work) {
        DataSource ds = JDBC.getJdbcTemplate().getDataSource();
        assert ds != null;
        Connection con = DataSourceUtils.getConnection(ds);
        try {
            con.setAutoCommit(false);
            T result = work.apply(JDBC);
            con.commit();
        } catch (Exception e) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
            throw new RuntimeException(e);
        } finally {
            DataSourceUtils.releaseConnection(con, ds);
        }
    }

    public static void doInTransaction(Runnable work) {
        doInTransaction(jdbc -> {
            work.run();
            return null;
        });
    }
}