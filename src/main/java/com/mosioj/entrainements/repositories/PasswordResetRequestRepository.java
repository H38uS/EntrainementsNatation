package com.mosioj.entrainements.repositories;

import com.mosioj.entrainements.entities.PasswordResetRequest;
import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PasswordResetRequestRepository {

    private static final NamedParameterJdbcTemplate jdbc = JdbcUtil.getJdbc();

    private static final RowMapper<PasswordResetRequest> MAPPER = (rs, rowNum) -> {
        PasswordResetRequest req = PasswordResetRequest.of(
                rs.getLong("user_id"),
                rs.getLong("token")
        );
        req.setId(rs.getLong("id"));
        req.setCreatedAt(rs.getObject("createdAt", LocalDateTime.class));
        return req;
    };

    public static boolean existsForUser(User user) {
        String sql = "SELECT * FROM PASSWORD_RESET_REQUEST WHERE user_id = :id";
        List<PasswordResetRequest> list = jdbc.query(
                sql,
                Map.of("id", user.getId()),
                MAPPER
        );
        return list.stream().anyMatch(PasswordResetRequest::isValid);
    }

    public static boolean exists(long userId, long token) {
        String sql = """
            SELECT COUNT(*) FROM PASSWORD_RESET_REQUEST
            WHERE user_id = :userId AND token = :token
            """;

        Long count = jdbc.queryForObject(
                sql,
                Map.of("userId", userId, "token", token),
                Long.class
        );
        return count != null && count > 0;
    }

    public static Optional<PasswordResetRequest> getRequest(long userId, long token) {
        String sql = """
            SELECT * FROM PASSWORD_RESET_REQUEST
            WHERE user_id = :userId AND token = :token
            """;

        List<PasswordResetRequest> list = jdbc.query(
                sql,
                Map.of("userId", userId, "token", token),
                MAPPER
        );
        return list.stream().findFirst();
    }

    public static void save(PasswordResetRequest request) {
        String sql = """
            INSERT INTO PASSWORD_RESET_REQUEST (user_id, token, createdAt)
            VALUES (:userId, :token, :createdAt)
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", request.getUserId())
                .addValue("token", request.getToken())
                .addValue("createdAt", request.getCreatedAt() != null
                        ? request.getCreatedAt()
                        : LocalDateTime.now());

        jdbc.update(sql, params);
    }

    public static void deleteForUser(long userId) {
        jdbc.update(
                "DELETE FROM PASSWORD_RESET_REQUEST WHERE user_id = :userId",
                Map.of("userId", userId)
        );
    }
}