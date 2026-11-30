package com.lexora.dao;

import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SystemDAO {
    public record Settings(boolean registrationOpen, String defaultLanguage) {}
    public record Activity(String action, String subject, String time) {}

    public Settings settings() throws SQLException {
        String sql = "SELECT setting_key, setting_value FROM app_settings WHERE setting_key IN ('allow_registration','default_language')";
        boolean registrationOpen = true;
        String language = "French";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                if ("allow_registration".equals(rows.getString(1))) registrationOpen = Boolean.parseBoolean(rows.getString(2));
                else language = rows.getString(2);
            }
        }
        return new Settings(registrationOpen, language);
    }

    public void update(Settings settings) throws SQLException {
        String sql = """
            INSERT INTO app_settings(setting_key, setting_value)
            VALUES ('allow_registration', ?), ('default_language', ?) AS incoming
            ON DUPLICATE KEY UPDATE setting_value = incoming.setting_value
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, Boolean.toString(settings.registrationOpen()));
            statement.setString(2, settings.defaultLanguage());
            statement.executeUpdate();
        }
    }

    public List<Activity> recentActivity() throws SQLException {
        String sql = """
            SELECT action, subject, event_time FROM (
                SELECT 'Account created' AS action, role AS subject, created_at AS event_time FROM users
                UNION ALL
                SELECT CONCAT('Lesson ', LOWER(approval_status)), title, updated_at FROM lessons
                UNION ALL
                SELECT 'Quiz attempt saved', l.title, a.attempted_at FROM quiz_attempts a
                    JOIN quizzes q ON q.quiz_id = a.quiz_id JOIN lessons l ON l.lesson_id = q.lesson_id
                UNION ALL
                SELECT 'Instructor feedback sent', COALESCE(l.title, 'Lesson removed'), f.created_at FROM feedback f
                    LEFT JOIN lessons l ON f.lesson_id = l.lesson_id
                UNION ALL
                SELECT IF(parent_post_id IS NULL, 'Discussion started', 'Discussion reply'), '', created_at FROM discussion_posts
                UNION ALL
                SELECT 'Setting changed', REPLACE(setting_key,'_',' '), updated_at FROM app_settings
                    WHERE setting_key IN ('allow_registration','default_language')
            ) events ORDER BY event_time DESC, action, subject LIMIT 25
            """;
        List<Activity> events = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) events.add(new Activity(rows.getString(1), rows.getString(2), rows.getString(3)));
        }
        return events;
    }
}
