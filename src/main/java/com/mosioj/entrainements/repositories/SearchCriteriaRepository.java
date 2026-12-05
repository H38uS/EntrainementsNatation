package com.mosioj.entrainements.repositories;

import com.mosioj.entrainements.entities.SearchCriteria;
import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SearchCriteriaRepository {

    private static final NamedParameterJdbcTemplate jdbc = JdbcUtil.getJdbc();

    private static final RowMapper<SearchCriteria> MAPPER = (rs, rowNum) -> {
        SearchCriteria criteria = SearchCriteria.build(
                rs.getObject("minimalSize", Integer.class),
                rs.getObject("maximalSize", Integer.class),
                rs.getObject("fromMonthInclusive", Integer.class),
                rs.getObject("toMonthInclusive", Integer.class)
        );

        Integer day = rs.getObject("dayOfWeek", Integer.class);
        if (day != null) {
            criteria.setDayOfWeek(day);
        }

        Long coachId = rs.getObject("coach", Long.class);
        if (coachId != null) {
            CoachRepository.getById(coachId).ifPresent(criteria::setCoach);
        }

        Long savedById = rs.getObject("savedBy", Long.class);
        if (savedById != null) {
            UserRepository.getUser(savedById).ifPresent(criteria::setUser);
        }

        criteria.setCreatedAt(rs.getObject("createdAt", LocalDateTime.class));
        return criteria;
    };

    public static Optional<SearchCriteria> of(User user) {
        List<SearchCriteria> list = jdbc.query(
                "SELECT * FROM SEARCH_CRITERIA WHERE savedBy = :userId",
                Map.of("userId", user.getId()),
                MAPPER
        );
        return list.stream().findFirst();
    }

    public static void deleteTheOneOf(User user) {
        jdbc.update(
                "DELETE FROM SEARCH_CRITERIA WHERE savedBy = :userId",
                Map.of("userId", user.getId())
        );
    }

    public static void save(SearchCriteria criteria) {
        String sql = """
            INSERT INTO SEARCH_CRITERIA (
                minimalSize, maximalSize, fromMonthInclusive, toMonthInclusive,
                dayOfWeek, coach, savedBy, createdAt
            ) VALUES (
                :minimalSize, :maximalSize, :fromMonth, :toMonth,
                :dayOfWeek, :coachId, :savedById, :createdAt
            )
            """;

        LocalDateTime now = LocalDateTime.now();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("minimalSize", criteria.getMinimalSize() == 0 && criteria.getMaximalSize() == Integer.MAX_VALUE
                        ? null : (criteria.getMinimalSize() == 0 ? null : criteria.getMinimalSize()))
                .addValue("maximalSize", criteria.getMaximalSize() == Integer.MAX_VALUE ? null : criteria.getMaximalSize())
                .addValue("fromMonth", criteria.getFromMonthInclusive() == 13 || criteria.getFromMonthInclusive() == 1
                        && criteria.getToMonthInclusive() == 12 ? null : criteria.getFromMonthInclusive())
                .addValue("toMonth", criteria.getToMonthInclusive() == -1 || criteria.getToMonthInclusive() == 12
                        && criteria.getFromMonthInclusive() == 1 ? null : criteria.getToMonthInclusive())
                .addValue("dayOfWeek", criteria.getRawDayOfWeek())
                .addValue("coachId", criteria.getCoach() != null ? criteria.getCoach().getId() : null)
                .addValue("savedById", criteria.getSavedBy() != null ? criteria.getSavedBy().getId() : null)
                .addValue("createdAt", criteria.getCreatedAt() != null ? criteria.getCreatedAt() : now);

        // Simplification robuste : on stocke les valeurs "brutes" quand c'est possible
        // Pour éviter les 0 / MAX_VALUE artificiels, on repasse par les champs via merge si besoin.
        // Version simple et correcte pour le comportement existant :
        params.addValue("minimalSize", nullIfDefaultMin(criteria));
        params.addValue("maximalSize", nullIfDefaultMax(criteria));
        params.addValue("fromMonth", nullIfDefaultFrom(criteria));
        params.addValue("toMonth", nullIfDefaultTo(criteria));

        jdbc.update(sql, params);
        criteria.setCreatedAt(now);
    }

    public static void update(SearchCriteria criteria) {
        String sql = """
            UPDATE SEARCH_CRITERIA SET
                minimalSize = :minimalSize,
                maximalSize = :maximalSize,
                fromMonthInclusive = :fromMonth,
                toMonthInclusive = :toMonth,
                dayOfWeek = :dayOfWeek,
                coach = :coachId
            WHERE savedBy = :savedById
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("minimalSize", nullIfDefaultMin(criteria))
                .addValue("maximalSize", nullIfDefaultMax(criteria))
                .addValue("fromMonth", nullIfDefaultFrom(criteria))
                .addValue("toMonth", nullIfDefaultTo(criteria))
                .addValue("dayOfWeek", criteria.getRawDayOfWeek())
                .addValue("coachId", criteria.getCoach() != null ? criteria.getCoach().getId() : null)
                .addValue("savedById", criteria.getSavedBy() != null ? criteria.getSavedBy().getId() : null);

        jdbc.update(sql, params);
    }

    private static Integer nullIfDefaultMin(SearchCriteria c) {
        int v = c.getMinimalSize();
        return v == 0 ? null : v;
    }

    private static Integer nullIfDefaultMax(SearchCriteria c) {
        int v = c.getMaximalSize();
        return v == Integer.MAX_VALUE ? null : v;
    }

    private static Integer nullIfDefaultFrom(SearchCriteria c) {
        // même logique que les getters quand les champs sont null
        if (c.getFromMonthInclusive() == 13) return null;
        if (c.getFromMonthInclusive() == 1 && c.getToMonthInclusive() == 12) return null;
        return c.getFromMonthInclusive();
    }

    private static Integer nullIfDefaultTo(SearchCriteria c) {
        if (c.getToMonthInclusive() == -1) return null;
        if (c.getFromMonthInclusive() == 1 && c.getToMonthInclusive() == 12) return null;
        return c.getToMonthInclusive();
    }
}