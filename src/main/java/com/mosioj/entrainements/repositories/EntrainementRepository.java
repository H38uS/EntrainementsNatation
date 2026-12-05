package com.mosioj.entrainements.repositories;

import com.mosioj.entrainements.entities.*;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class EntrainementRepository {

    private static final NamedParameterJdbcTemplate jdbc = JdbcUtil.getJdbc();
    public static final int MAX_RESULT = 10;

    // =====================================================================
    // RowMapper
    // =====================================================================

    private static final RowMapper<Training> TRAINING_MAPPER = (rs, rowNum) -> mapTraining(rs);

    private static Training mapTraining(ResultSet rs) throws SQLException {
        Training t = new Training();

        t.setId(rs.getLong("id"));
        t.setText(rs.getString("text"));
        t.withSize(rs.getInt("size"));
        t.setDateSeance(rs.getObject("date_seance", LocalDate.class));

        t.setRequiresPull(rs.getObject("requiresPull", Boolean.class));
        t.setRequiresPlaques(rs.getObject("requiresPlaques", Boolean.class));
        t.setRequiresPalmes(rs.getObject("requiresPalmes", Boolean.class));

        Boolean isLongCourse = rs.getObject("isLongCourse", Boolean.class);
        if (isLongCourse != null) {
            t.setIsLongCourse(isLongCourse);
        }

        Boolean isCourseSizeDefinedForSure = rs.getObject("isCourseSizeDefinedForSure", Boolean.class);
        if (isCourseSizeDefinedForSure != null) {
            t.setIsCourseSizeDefinedForSure(isCourseSizeDefinedForSure);
        }

        t.setCreatedAt(rs.getObject("createdAt", LocalDateTime.class));
        t.setUpdatedAt(rs.getObject("updatedAt", LocalDateTime.class));

        Long coachId = rs.getObject("coach", Long.class);
        if (coachId != null) {
            CoachRepository.getById(coachId).ifPresent(t::withCoach);
        }

        Long createdById = rs.getObject("createdBy", Long.class);
        if (createdById != null) {
            UserRepository.getUser(createdById).ifPresent(t::setCreatedBy);
        }

        t.postLoad();
        return t;
    }

    // =====================================================================
    // Lectures
    // =====================================================================

    public static Set<LocalDate> getDoublons() {
        String sql = """
                SELECT t.date_seance
                FROM TRAINING t
                WHERE t.id IN (
                    SELECT MAX(o.id)
                    FROM TRAINING o
                    GROUP BY o.date_seance, o.coach, o.size
                    HAVING COUNT(1) > 1
                )
                LIMIT 10
                """;

        return new HashSet<>(jdbc.query(sql, (rs, i) -> rs.getObject("date_seance", LocalDate.class)));
    }

    public static List<Training> getTrainings(LocalDate date, int size, Coach coach) {
        String sql = """
                SELECT * FROM TRAINING
                WHERE size = :size
                  AND date_seance = :date
                  AND (coach = :coachId OR (:coachId IS NULL AND coach IS NULL))
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("size", size)
                .addValue("date", date)
                .addValue("coachId", coach != null ? coach.getId() : null);

        return jdbc.query(sql, params, TRAINING_MAPPER);
    }

    public static Optional<Training> getARandomTraining() {
        String sql = "SELECT * FROM TRAINING ORDER BY RAND() LIMIT 1";
        List<Training> list = jdbc.query(sql, TRAINING_MAPPER);
        return list.stream().findFirst();
    }

    public static Optional<Training> getATraining() {
        String sql = "SELECT * FROM TRAINING LIMIT 1";
        List<Training> list = jdbc.query(sql, TRAINING_MAPPER);
        return list.stream().findFirst();
    }

    public static Optional<Training> getById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        String sql = "SELECT * FROM TRAINING WHERE id = :id";
        List<Training> list = jdbc.query(sql, Map.of("id", id), TRAINING_MAPPER);
        return list.stream().findFirst();
    }

    public static List<Training> getTrainings(SearchCriteria criteria, String orderClause, int limit, int firstRow) {
        String order = "rand()".equalsIgnoreCase(orderClause.trim())
                ? "RAND()"
                : orderClause + ", createdAt DESC";

        String operator = criteria.shouldUseOrOperator() ? " OR " : " AND ";

        String sql = """
                SELECT t.* FROM TRAINING t
                WHERE t.size >= :minSize
                  AND t.size <= :maxSize
                  AND (
                        EXTRACT(MONTH FROM t.date_seance) >= :from
                        %s
                        EXTRACT(MONTH FROM t.date_seance) <= :to
                      )
                  AND (t.coach = :coachId OR :coachId IS NULL)
                  AND (DAYOFWEEK(t.date_seance) = :day OR :day IS NULL)
                  AND (:fav <> 1 OR EXISTS (
                        SELECT 1 FROM SAVED_TRAINING s
                        WHERE s.trainingId = t.id AND s.userId = :userId
                      ))
                ORDER BY %s
                LIMIT :limit OFFSET :offset
                """.formatted(operator, order);

        MapSqlParameterSource params = buildSearchParams(criteria)
                .addValue("limit", limit)
                .addValue("offset", firstRow);

        return jdbc.query(sql, params, TRAINING_MAPPER);
    }

    public static long getNbOfResults(SearchCriteria criteria) {
        String operator = criteria.shouldUseOrOperator() ? " OR " : " AND ";

        String sql = """
                SELECT COUNT(*) FROM TRAINING t
                WHERE t.size >= :minSize
                  AND t.size <= :maxSize
                  AND (
                        EXTRACT(MONTH FROM t.date_seance) >= :from
                        %s
                        EXTRACT(MONTH FROM t.date_seance) <= :to
                      )
                  AND (t.coach = :coachId OR :coachId IS NULL)
                  AND (DAYOFWEEK(t.date_seance) = :day OR :day IS NULL)
                  AND (:fav <> 1 OR EXISTS (
                        SELECT 1 FROM SAVED_TRAINING s
                        WHERE s.trainingId = t.id AND s.userId = :userId
                      ))
                """.formatted(operator);

        Long count = jdbc.queryForObject(sql, buildSearchParams(criteria), Long.class);
        return count != null ? count : 0L;
    }

    private static MapSqlParameterSource buildSearchParams(SearchCriteria criteria) {
        return new MapSqlParameterSource()
                .addValue("minSize", criteria.getMinimalSize())
                .addValue("maxSize", criteria.getMaximalSize())
                .addValue("from", criteria.getFromMonthInclusive())
                .addValue("to", criteria.getToMonthInclusive())
                .addValue("coachId", criteria.getCoach() != null ? criteria.getCoach().getId() : null)
                .addValue("day", criteria.getDayOfWeek())
                .addValue("fav", criteria.getOnlInMyFav() ? 1 : 0)
                .addValue("userId", criteria.getForUser() != null ? criteria.getForUser().getId() : null);
    }

    public static List<AuditTraining> getAuditById(Long id) {
        String sql = "SELECT * FROM AUDIT_TRAINING WHERE trainingId = :id ORDER BY updatedAt DESC";

        return jdbc.query(sql, Map.of("id", id), (rs, rowNum) -> {
            AuditTraining audit = new AuditTraining();
            audit.setId(rs.getLong("id"));
            audit.setTrainingId(rs.getLong("trainingId"));
            audit.setText(rs.getString("text"));
            audit.setRequiresPull(rs.getObject("requiresPull", Boolean.class));
            audit.setRequiresPlaques(rs.getObject("requiresPlaques", Boolean.class));
            audit.setRequiresPalmes(rs.getObject("requiresPalmes", Boolean.class));
            audit.setDateSeance(rs.getObject("date_seance", LocalDate.class));
            audit.setSize(rs.getInt("size"));
            audit.setIsLongCourse(rs.getObject("isLongCourse", Boolean.class));
            audit.setIsCourseSizeDefinedForSure(rs.getObject("isCourseSizeDefinedForSure", Boolean.class));
            audit.setUpdatedAt(rs.getObject("updatedAt", LocalDateTime.class));
            audit.setModificationType(rs.getString("modificationType"));

            Long coachId = rs.getObject("coach", Long.class);
            if (coachId != null) {
                CoachRepository.getById(coachId).ifPresent(audit::setCoach);
            }

            Long createdById = rs.getObject("createdBy", Long.class);
            if (createdById != null) {
                UserRepository.getUser(createdById).ifPresent(audit::setCreatedBy);
            }

            Long updatedById = rs.getObject("updatedBy", Long.class);
            if (updatedById != null) {
                UserRepository.getUser(updatedById).ifPresent(audit::setUpdatedBy);
            }

            return audit;
        });
    }

    public static boolean exists(String trainingText) {
        String sql = """
                SELECT COUNT(*) FROM TRAINING
                WHERE REPLACE(text, ' ', '') = :text
                """;

        Long count = jdbc.queryForObject(sql,
                Map.of("text", trainingText.replace(" ", "")),
                Long.class);

        return count != null && count > 0;
    }

    // =====================================================================
    // Écriture
    // =====================================================================

    public static void saveAudit(AuditTraining audit) {
        String sql = """
                INSERT INTO AUDIT_TRAINING (
                    trainingId, coach, createdBy, text,
                    requiresPull, requiresPlaques, requiresPalmes,
                    date_seance, size, isLongCourse, isCourseSizeDefinedForSure,
                    updatedAt, updatedBy, modificationType
                ) VALUES (
                    :trainingId, :coachId, :createdById, :text,
                    :requiresPull, :requiresPlaques, :requiresPalmes,
                    :dateSeance, :size, :isLongCourse, :isCourseSizeDefinedForSure,
                    :updatedAt, :updatedById, :modificationType
                )
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("trainingId", audit.getTrainingId())
                .addValue("coachId", audit.getCoach() != null ? audit.getCoach().getId() : null)
                .addValue("createdById", audit.getCreatedBy() != null ? audit.getCreatedBy().getId() : null)
                .addValue("text", audit.getText())
                .addValue("requiresPull", audit.getRequiresPull())
                .addValue("requiresPlaques", audit.getRequiresPlaques())
                .addValue("requiresPalmes", audit.getRequiresPalmes())
                .addValue("dateSeance", audit.getDateSeance())
                .addValue("size", audit.getSize())
                .addValue("isLongCourse", audit.getIsLongCourse())
                .addValue("isCourseSizeDefinedForSure", audit.getIsCourseSizeDefinedForSure())
                .addValue("updatedAt", LocalDateTime.now())
                .addValue("updatedById", audit.getUpdatedBy() != null ? audit.getUpdatedBy().getId() : null)
                .addValue("modificationType", audit.getModificationType());

        jdbc.update(sql, params);
    }

    public static long save(Training training) {
        String sql = """
                INSERT INTO TRAINING (
                    text, size, date_seance, coach, createdBy,
                    requiresPull, requiresPlaques, requiresPalmes,
                    isLongCourse, isCourseSizeDefinedForSure,
                    createdAt, updatedAt
                ) VALUES (
                    :text, :size, :dateSeance, :coachId, :createdById,
                    :requiresPull, :requiresPlaques, :requiresPalmes,
                    :isLongCourse, :isCourseSizeDefinedForSure,
                    :createdAt, :updatedAt
                )
                """;

        LocalDateTime now = LocalDateTime.now();

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("text", training.getText())
                .addValue("size", training.getSize())
                .addValue("dateSeance", training.getDateSeance())
                .addValue("coachId", training.getCoach().map(Coach::getId).orElse(null))
                .addValue("createdById", training.getCreatedBy() != null ? training.getCreatedBy().getId() : null)
                .addValue("requiresPull", training.doesRequirePull())
                .addValue("requiresPlaques", training.doesRequirePlaques())
                .addValue("requiresPalmes", training.doesRequirePalmes())
                .addValue("isLongCourse", training.isLongCourse())
                .addValue("isCourseSizeDefinedForSure", training.isCourseSizeDefinedForSure())
                .addValue("createdAt", training.getCreatedAt() != null ? training.getCreatedAt() : now)
                .addValue("updatedAt", now);

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Impossible de récupérer l'id généré pour TRAINING");
        }

        long id = key.longValue();
        training.setId(id);
        return id;
    }

    public static void update(Training training) {
        String sql = """
                UPDATE TRAINING SET
                    text = :text,
                    size = :size,
                    date_seance = :dateSeance,
                    coach = :coachId,
                    requiresPull = :requiresPull,
                    requiresPlaques = :requiresPlaques,
                    requiresPalmes = :requiresPalmes,
                    isLongCourse = :isLongCourse,
                    isCourseSizeDefinedForSure = :isCourseSizeDefinedForSure,
                    updatedAt = :updatedAt
                WHERE id = :id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", training.getId())
                .addValue("text", training.getText())
                .addValue("size", training.getSize())
                .addValue("dateSeance", training.getDateSeance())
                .addValue("coachId", training.getCoach().map(Coach::getId).orElse(null))
                .addValue("requiresPull", training.doesRequirePull())
                .addValue("requiresPlaques", training.doesRequirePlaques())
                .addValue("requiresPalmes", training.doesRequirePalmes())
                .addValue("isLongCourse", training.isLongCourse())
                .addValue("isCourseSizeDefinedForSure", training.isCourseSizeDefinedForSure())
                .addValue("updatedAt", LocalDateTime.now());

        jdbc.update(sql, params);
    }

    public static void deleteIt(long trainingId, User deleteBy) {
        JdbcUtil.doInTransaction(() -> {
            Optional<Training> opt = getById(trainingId);
            if (opt.isEmpty()) {
                return;
            }

            Training training = opt.get();

            // Audit
            String auditSql = """
                    INSERT INTO AUDIT_TRAINING (
                        trainingId, coach, createdBy, text,
                        requiresPull, requiresPlaques, requiresPalmes,
                        date_seance, size, isLongCourse, isCourseSizeDefinedForSure,
                        updatedAt, updatedBy, modificationType
                    ) VALUES (
                        :trainingId, :coachId, :createdById, :text,
                        :requiresPull, :requiresPlaques, :requiresPalmes,
                        :dateSeance, :size, :isLongCourse, :isCourseSizeDefinedForSure,
                        :updatedAt, :updatedById, 'DELETE'
                    )
                    """;

            MapSqlParameterSource auditParams = new MapSqlParameterSource()
                    .addValue("trainingId", training.getId())
                    .addValue("coachId", training.getCoach().map(Coach::getId).orElse(null))
                    .addValue("createdById", training.getCreatedBy() != null ? training.getCreatedBy().getId() : null)
                    .addValue("text", training.getText())
                    .addValue("requiresPull", training.doesRequirePull())
                    .addValue("requiresPlaques", training.doesRequirePlaques())
                    .addValue("requiresPalmes", training.doesRequirePalmes())
                    .addValue("dateSeance", training.getDateSeance())
                    .addValue("size", training.getSize())
                    .addValue("isLongCourse", training.isLongCourse())
                    .addValue("isCourseSizeDefinedForSure", training.isCourseSizeDefinedForSure())
                    .addValue("updatedAt", LocalDateTime.now())
                    .addValue("updatedById", deleteBy != null ? deleteBy.getId() : null);

            jdbc.update(auditSql, auditParams);

            // Favoris
            jdbc.update("DELETE FROM SAVED_TRAINING WHERE trainingId = :id", Map.of("id", trainingId));

            // Entraînement
            jdbc.update("DELETE FROM TRAINING WHERE id = :id", Map.of("id", trainingId));
        });
    }
}