package com.mosioj.entrainements.repositories;

import com.mosioj.entrainements.entities.UserRole;
import com.mosioj.entrainements.utils.db.JdbcUtil;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.List;
import java.util.Map;

public class UserRoleRepository {

	private static final NamedParameterJdbcTemplate jdbc = JdbcUtil.getJdbc();

	private static final RowMapper<UserRole> ROLE_MAPPER = (rs, rowNum) -> {
		UserRole role = new UserRole();
		role.setId(rs.getLong("id"));
		role.setEmail(rs.getString("email"));
		role.setRole(rs.getString("role"));
		return role;
	};

	public static List<UserRole> getUserRole(String roleName) {
		return jdbc.query(
				"SELECT * FROM USER_ROLES WHERE role = :role",
				Map.of("role", roleName),
				ROLE_MAPPER
		);
	}

	public static List<UserRole> getRolesForEmail(String email) {
		return jdbc.query(
				"SELECT * FROM USER_ROLES WHERE email = :email",
				Map.of("email", email),
				ROLE_MAPPER
		);
	}

	public static void save(UserRole role) {
		jdbc.update(
				"INSERT INTO USER_ROLES (email, role) VALUES (:email, :role)",
				Map.of(
						"email", role.getEmail(),
						"role", role.getRole()
				)
		);
	}

	public static void deleteForEmail(String email) {
		jdbc.update(
				"DELETE FROM USER_ROLES WHERE email = :email",
				Map.of("email", email)
		);
	}
}