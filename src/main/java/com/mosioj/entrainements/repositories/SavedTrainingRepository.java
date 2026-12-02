package com.mosioj.entrainements.repositories;

import com.mosioj.entrainements.entities.SavedTraining;
import com.mosioj.entrainements.entities.Training;
import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SavedTrainingRepository {

    private static final NamedParameterJdbcTemplate jdbc = JdbcUtil.getJdbc();

    private SavedTrainingRepository() {
        // Forbidden
    }

    private static final RowMapper<SavedTraining> SAVED_MAPPER = (rs, rowNum) -> {
        SavedTraining st = new SavedTraining();
        st.setId(rs.getLong("id"));

        Long userId = rs.getObject("userId", Long.class);
        if (userId != null) {
            UserRepository.getUser(userId).ifPresent(st::setByUser);
        }

        Long trainingId = rs.getObject("trainingId", Long.class);
        if (trainingId != null) {
            EntrainementRepository.getById(trainingId).ifPresent(st::setTraining);
        }

        st.setCreatedAt(rs.getObject("createdAt", LocalDateTime.class));
        return st;
    };

    public static List<Training> getSavedTrainingsOf(User user) {
        String sql = """
            SELECT st.* FROM SAVED_TRAINING st
            WHERE st.userId = :userId
            ORDER BY st.createdAt
            """;

        List<SavedTraining> saved = jdbc.query(
                sql,
                Map.of("userId", user.getId()),
                SAVED_MAPPER
        );

        return saved.stream()
                .map(SavedTraining::getTraining)
                .collect(Collectors.toList());
    }

    public static Optional<SavedTraining> of(User user, Training training) {
        String sql = """
            SELECT * FROM SAVED_TRAINING
            WHERE userId = :userId
              AND trainingId = :trainingId
            """;

        List<SavedTraining> list = jdbc.query(
                sql,
                Map.of(
                        "userId", user.getId(),
                        "trainingId", training.getId()
                ),
                SAVED_MAPPER
        );
        return list.stream().findFirst();
    }

    public static void delete(User user, Training training) {
        jdbc.update(
                "DELETE FROM SAVED_TRAINING WHERE userId = :userId AND trainingId = :trainingId",
                Map.of(
                        "userId", user.getId(),
                        "trainingId", training.getId()
                )
        );
    }

    public static void save(SavedTraining savedTraining) {
        String sql = """
            INSERT INTO SAVED_TRAINING (userId, trainingId, createdAt)
            VALUES (:userId, :trainingId, :createdAt)
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", savedTraining.getByUser().getId())
                .addValue("trainingId", savedTraining.getTraining().getId())
                .addValue("createdAt", savedTraining.getCreatedAt() != null
                        ? savedTraining.getCreatedAt()
                        : LocalDateTime.now());

        jdbc.update(sql, params);
    }
}