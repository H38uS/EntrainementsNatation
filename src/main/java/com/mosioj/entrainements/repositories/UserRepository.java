package com.mosioj.entrainements.repositories;

import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.entities.UserRole;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDateTime;
import java.util.*;

public class UserRepository {

    private static final NamedParameterJdbcTemplate jdbc = JdbcUtil.getJdbc();

    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> {
        User user = new User(rs.getString("email"), rs.getString("password"));
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setCreatedAt(rs.getObject("createdAt", LocalDateTime.class));
        user.setUpdatedAt(rs.getObject("updatedAt", LocalDateTime.class));

        // Chargement des rôles
        Set<UserRole> roles = new HashSet<>(UserRoleRepository.getRolesForEmail(user.getEmail()));
        user.setRoles(roles);

        return user;
    };

    public static Optional<User> getUser(String email) {
        if (email == null) {
            return Optional.empty();
        }
        List<User> list = jdbc.query(
                "SELECT * FROM USERS WHERE email = :email",
                Map.of("email", email),
                USER_MAPPER
        );
        return list.stream().findFirst();
    }

    public static Optional<User> getUser(long id) {
        List<User> list = jdbc.query(
                "SELECT * FROM USERS WHERE id = :id",
                Map.of("id", id),
                USER_MAPPER
        );
        return list.stream().findFirst();
    }

    public static List<User> getUsers() {
        return jdbc.query(
                "SELECT * FROM USERS ORDER BY createdAt DESC",
                USER_MAPPER
        );
    }

    public static void delete(String email) {
        JdbcUtil.doInTransaction(() -> {
            // On peut aussi supprimer les rôles et autres dépendances si besoin
            jdbc.update("DELETE FROM USER_ROLES WHERE email = :email", Map.of("email", email));
            jdbc.update("DELETE FROM USERS WHERE email = :email", Map.of("email", email));
        });
    }

    public static long save(User user) {
        String sql = """
            INSERT INTO USERS (email, name, password, createdAt, updatedAt)
            VALUES (:email, :name, :password, :createdAt, :updatedAt)
            """;

        LocalDateTime now = LocalDateTime.now();

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("email", user.getEmail())
                .addValue("name", user.getName())
                .addValue("password", user.getPassword())
                .addValue("createdAt", user.getCreatedAt() != null ? user.getCreatedAt() : now)
                .addValue("updatedAt", now);

        var keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Impossible de récupérer l'id généré pour USERS");
        }
        long id = key.longValue();
        user.setId(id);
        return id;
    }

    public static void update(User user) {
        String sql = """
            UPDATE USERS SET
                name = :name,
                password = :password,
                updatedAt = :updatedAt
            WHERE id = :id
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", user.getId())
                .addValue("name", user.getName())
                .addValue("password", user.getPassword())
                .addValue("updatedAt", LocalDateTime.now());

        jdbc.update(sql, params);
    }
}