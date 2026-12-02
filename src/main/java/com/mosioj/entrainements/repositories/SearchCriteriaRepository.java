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

        criteria.setDayOfWeek(rs.getObject("dayOfWeek") != null ? rs.getInt("dayOfWeek") : 0);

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
        String sql = "SELECT * FROM SEARCH_CRITERIA WHERE savedBy = :userId";
        List<SearchCriteria> list = jdbc.query(
                sql,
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

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("minimalSize", criteria.getMinimalSize())
                .addValue("maximalSize", criteria.getMaximalSize())
                .addValue("fromMonth", criteria.getFromMonthInclusive())
                .addValue("toMonth", criteria.getToMonthInclusive())
                .addValue("dayOfWeek", criteria.getDayOfWeek())
                .addValue("coachId", criteria.getCoach() != null ? criteria.getCoach().getId() : null)
                .addValue("savedById", criteria.getSavedBy() != null ? criteria.getSavedBy().getId() : null)
                .addValue("createdAt", criteria.getCreatedAt() != null
                        ? criteria.getCreatedAt()
                        : LocalDateTime.now());

        jdbc.update(sql, params);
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
                .addValue("minimalSize", criteria.getMinimalSize())
                .addValue("maximalSize", criteria.getMaximalSize())
                .addValue("fromMonth", criteria.getFromMonthInclusive())
                .addValue("toMonth", criteria.getToMonthInclusive())
                .addValue("dayOfWeek", criteria.getDayOfWeek())
                .addValue("coachId", criteria.getCoach() != null ? criteria.getCoach().getId() : null)
                .addValue("savedById", criteria.getSavedBy() != null ? criteria.getSavedBy().getId() : null);

        jdbc.update(sql, params);
    }
}