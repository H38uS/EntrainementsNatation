package com.mosioj.entrainements.utils.db;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;

public final class JdbcUtil {

    private static final NamedParameterJdbcTemplate JDBC;

    static {
        try {
            Context ctx = new InitialContext();
            DataSource ds = (DataSource) ctx.lookup("java:comp/env/jdbc/web-db");
            JDBC = new NamedParameterJdbcTemplate(ds);
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Impossible de trouver le DataSource jdbc/web-db : " + e.getMessage());
        }
    }

    private JdbcUtil() {}

    public static NamedParameterJdbcTemplate getJdbc() {
        return JDBC;
    }

    /**
     * Exécute du travail dans une transaction manuelle simple.
     */
    public static <T> T doInTransaction(Function<NamedParameterJdbcTemplate, T> work) {
        DataSource ds = JDBC.getJdbcTemplate().getDataSource();
        Connection con = DataSourceUtils.getConnection(ds);
        try {
            con.setAutoCommit(false);
            T result = work.apply(JDBC);
            con.commit();
            return result;
        } catch (Exception e) {
            try { con.rollback(); } catch (SQLException ignored) {}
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