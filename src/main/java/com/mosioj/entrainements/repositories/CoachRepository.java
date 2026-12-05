package com.mosioj.entrainements.repositories;

import com.mosioj.entrainements.entities.Coach;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CoachRepository {

    private static final NamedParameterJdbcTemplate jdbc = JdbcUtil.getJdbc();

    private static final RowMapper<Coach> COACH_MAPPER = (rs, rowNum) -> {
        Coach coach = new Coach(rs.getString("name"));
        coach.setId(rs.getLong("id"));
        coach.setClub(rs.getString("club"));
        return coach;
    };

    public static List<Coach> getCoach() {
        return jdbc.query("SELECT * FROM COACH ORDER BY name", COACH_MAPPER);
    }

    public static Optional<Coach> getById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        List<Coach> list = jdbc.query(
                "SELECT * FROM COACH WHERE id = :id",
                Map.of("id", id),
                COACH_MAPPER
        );
        return list.stream().findFirst();
    }

    public static Optional<Coach> getCoachForName(String name) {
        if (StringUtils.isBlank(name)) {
            return Optional.empty();
        }
        List<Coach> list = jdbc.query(
                "SELECT * FROM COACH WHERE name = :name",
                Map.of("name", name),
                COACH_MAPPER
        );
        return list.stream().findFirst();
    }

    public static void addCoach(String coachName) {
        jdbc.update(
                "INSERT INTO COACH (name) VALUES (:name)",
                Map.of("name", coachName)
        );
    }
}