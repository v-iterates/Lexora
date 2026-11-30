package com.lexora.dao;

import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfileDAO {
    public record Profile(String name, String email, String language) {}

    public Profile find(int id) throws SQLException {
        String sql = """
            SELECT u.full_name, u.email,
                COALESCE(p.target_language, (SELECT setting_value FROM app_settings WHERE setting_key = 'default_language'), '') AS language
            FROM users u LEFT JOIN learner_preferences p ON p.learner_id = u.user_id
            WHERE u.user_id = ? AND u.role = 'LEARNER' AND u.is_active
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? new Profile(row.getString("full_name"), row.getString("email"),
                    row.getString("language")) : null;
            }
        }
    }

    public boolean update(int id, Profile profile) throws SQLException {
        String update = "UPDATE users SET full_name = ?, email = ? WHERE user_id = ? AND role = 'LEARNER' AND is_active";
        String preference = """
            INSERT INTO learner_preferences(learner_id, target_language) VALUES (?, ?)
            ON DUPLICATE KEY UPDATE target_language = ?
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement user = connection.prepareStatement(update);
             PreparedStatement language = connection.prepareStatement(preference)) {
            connection.setAutoCommit(false);
            try {
                user.setString(1, profile.name());
                user.setString(2, profile.email());
                user.setInt(3, id);
                if (user.executeUpdate() != 1) {
                    connection.rollback();
                    return false;
                }
                language.setInt(1, id);
                language.setString(2, profile.language());
                language.setString(3, profile.language());
                language.executeUpdate();
                connection.commit();
                return true;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }
}
