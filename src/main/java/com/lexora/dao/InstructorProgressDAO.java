package com.lexora.dao;

import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructorProgressDAO {
    public record LessonStats(String lesson, int learners, int attempts, Integer averageBest) {}
    public record Result(int learnerId, int lessonId, String learner, String lesson, int score, int attempts) {}
    public record Feedback(String person, String lesson, String message) {}

    public List<LessonStats> analytics(int instructorId) throws SQLException {
        String sql = """
            SELECT l.title, COUNT(p.progress_id) AS learner_count, COALESCE(SUM(p.attempts), 0) AS attempt_count,
                ROUND(AVG(p.best_score)) AS average_best
            FROM lessons l
            LEFT JOIN lesson_progress p ON p.lesson_id = l.lesson_id AND p.attempts > 0
            WHERE l.instructor_id = ? GROUP BY l.lesson_id, l.title ORDER BY l.title
            """;
        List<LessonStats> results = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, instructorId);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    results.add(new LessonStats(row.getString("title"), row.getInt("learner_count"),
                        row.getInt("attempt_count"), row.getObject("average_best", Integer.class)));
                }
            }
        }
        return results;
    }

    public List<Result> results(int instructorId) throws SQLException {
        String sql = """
            SELECT u.user_id, u.full_name, l.lesson_id, l.title, p.best_score, p.attempts
            FROM lesson_progress p JOIN lessons l ON l.lesson_id = p.lesson_id
            JOIN users u ON u.user_id = p.learner_id
            WHERE l.instructor_id = ? AND p.attempts > 0 AND u.role = 'LEARNER' AND u.is_active
            ORDER BY l.title, u.full_name, u.user_id
            """;
        List<Result> results = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, instructorId);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    results.add(new Result(row.getInt("user_id"), row.getInt("lesson_id"),
                        row.getString("full_name"), row.getString("title"),
                        row.getInt("best_score"), row.getInt("attempts")));
                }
            }
        }
        return results;
    }

    public boolean sendFeedback(int instructorId, int learnerId, int lessonId, String message) throws SQLException {
        String sql = """
            INSERT INTO feedback(instructor_id, learner_id, lesson_id, message)
            SELECT l.instructor_id, p.learner_id, l.lesson_id, ?
            FROM lesson_progress p JOIN lessons l ON l.lesson_id = p.lesson_id
            JOIN users u ON u.user_id = p.learner_id
            WHERE l.instructor_id = ? AND p.learner_id = ? AND l.lesson_id = ?
                AND p.attempts > 0 AND u.role = 'LEARNER' AND u.is_active
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, message);
            statement.setInt(2, instructorId);
            statement.setInt(3, learnerId);
            statement.setInt(4, lessonId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<Feedback> feedback(int userId, boolean received) throws SQLException {
        String senderOrRecipient = received ? "f.instructor_id" : "f.learner_id";
        String owner = received ? "f.learner_id" : "f.instructor_id";
        String sql = """
            SELECT u.full_name, l.title, f.message FROM feedback f
            JOIN users u ON u.user_id = %s LEFT JOIN lessons l ON l.lesson_id = f.lesson_id
            WHERE %s = ? ORDER BY f.feedback_id DESC
            """.formatted(senderOrRecipient, owner);
        List<Feedback> results = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    results.add(new Feedback(row.getString("full_name"), row.getString("title"), row.getString("message")));
                }
            }
        }
        return results;
    }
}
