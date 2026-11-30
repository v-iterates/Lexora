package com.lexora.dao;

import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProgressDAO {
    public record Entry(int lessonId, String title, Integer bestScore, int attempts) {}

    public List<Entry> findForLearner(int learnerId) throws SQLException {
        String sql = """
            SELECT l.lesson_id, l.title, p.best_score, COALESCE(p.attempts, 0) AS attempts
            FROM lessons l
            LEFT JOIN lesson_progress p ON p.lesson_id = l.lesson_id AND p.learner_id = ?
            WHERE l.approval_status = 'APPROVED'
            ORDER BY l.lesson_id
            """;
        List<Entry> entries = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, learnerId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    entries.add(new Entry(rows.getInt("lesson_id"), rows.getString("title"),
                        rows.getObject("best_score", Integer.class), rows.getInt("attempts")));
                }
            }
        }
        return entries;
    }

    public Integer findBestScore(int learnerId, int lessonId) throws SQLException {
        String sql = "SELECT best_score FROM lesson_progress WHERE learner_id = ? AND lesson_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, learnerId);
            statement.setInt(2, lessonId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? row.getObject("best_score", Integer.class) : null;
            }
        }
    }

    public void recordAttempt(int learnerId, int lessonId, int score, int questionCount) throws SQLException {
        String attemptSql = """
            INSERT INTO quiz_attempts(learner_id, quiz_id, score, total_questions)
            SELECT ?, quiz_id, ?, ? FROM quizzes WHERE lesson_id = ?
            """;
        String progressSql = """
            INSERT INTO lesson_progress(learner_id, lesson_id, status, best_score, attempts, started_at, completed_at)
            VALUES (?, ?, 'COMPLETED', ?, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE
                status = 'COMPLETED',
                best_score = GREATEST(COALESCE(best_score, 0), ?),
                attempts = attempts + 1,
                started_at = COALESCE(started_at, CURRENT_TIMESTAMP),
                completed_at = COALESCE(completed_at, CURRENT_TIMESTAMP)
            """;
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement attempt = connection.prepareStatement(attemptSql);
                 PreparedStatement progress = connection.prepareStatement(progressSql)) {
                attempt.setInt(1, learnerId);
                attempt.setInt(2, score);
                attempt.setInt(3, questionCount);
                attempt.setInt(4, lessonId);
                if (attempt.executeUpdate() != 1) throw new SQLException("Quiz no longer exists.");

                progress.setInt(1, learnerId);
                progress.setInt(2, lessonId);
                progress.setInt(3, score);
                progress.setInt(4, score);
                progress.executeUpdate();
                connection.commit();
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }
}
