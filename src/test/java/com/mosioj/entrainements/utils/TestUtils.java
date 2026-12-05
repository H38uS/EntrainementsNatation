package com.mosioj.entrainements.utils;

import com.mosioj.entrainements.entities.User;
import com.mosioj.entrainements.repositories.UserRepository;

import java.sql.SQLException;

public class TestUtils {
    public static User anyUser() throws SQLException {
        return UserRepository.getUsers()
                .stream()
                .findFirst()
                .orElseThrow(() -> new SQLException("Aucun user en base pour les tests"));
    }
}
