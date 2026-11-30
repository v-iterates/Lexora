package com.lexora.dao;

import com.lexora.model.QuizQuestion;
import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class QuizDAO {
    public List<QuizQuestion> findQuestions(int lessonId) throws SQLException {
        return findQuestions(lessonId, "APPROVED");
    }

    public List<QuizQuestion> findPendingQuestions(int lessonId) throws SQLException {
        return findQuestions(lessonId, "PENDING");
    }

    private List<QuizQuestion> findQuestions(int lessonId, String status) throws SQLException {
        String sql = """
            SELECT q.question_id, q.question_text, q.option_a, q.option_b,
                   q.option_c, q.option_d, q.correct_option, q.explanation
            FROM questions q
            JOIN quizzes z ON z.quiz_id = q.quiz_id
            JOIN lessons l ON l.lesson_id = z.lesson_id
            WHERE l.lesson_id = ? AND l.approval_status = ?
            ORDER BY q.question_id
            """;
        List<QuizQuestion> questions = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lessonId);
            statement.setString(2, status);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    Map<String, String> options = Map.of(
                        "A", rows.getString("option_a"), "B", rows.getString("option_b"),
                        "C", rows.getString("option_c"), "D", rows.getString("option_d"));
                    questions.add(new QuizQuestion(rows.getInt("question_id"),
                        rows.getString("question_text"), options,
                        rows.getString("correct_option"), rows.getString("explanation")));
                }
            }
        }
        return questions;
    }
}
