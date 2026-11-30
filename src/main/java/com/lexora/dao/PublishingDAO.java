package com.lexora.dao;

import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PublishingDAO {
    public record Submission(String title, String language, String level, String story, String culturalNote,
                             String question, List<String> options, String answer, String explanation) {}
    public record Entry(int id, String title, String language, String level, String status, String instructor) {}
    public record Preview(String title, String story, String culturalNote, long version) {}
    public record Revision(String status, long version, Submission submission) {}

    public List<Entry> findSubmissions(Integer instructorId) throws SQLException {
        String filter = instructorId == null ? "l.approval_status = 'PENDING'" : "l.instructor_id = ?";
        String sql = """
            SELECT l.lesson_id, l.title, l.language, l.proficiency_level, l.approval_status, u.full_name
            FROM lessons l LEFT JOIN users u ON u.user_id = l.instructor_id
            WHERE %s ORDER BY l.lesson_id DESC
            """.formatted(filter);
        List<Entry> entries = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (instructorId != null) statement.setInt(1, instructorId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    entries.add(new Entry(rows.getInt("lesson_id"), rows.getString("title"),
                        rows.getString("language"), rows.getString("proficiency_level"),
                        rows.getString("approval_status"), rows.getString("full_name")));
                }
            }
        }
        return entries;
    }

    public Preview findPending(int lessonId) throws SQLException {
        String sql = """
            SELECT title, content, cultural_note, UNIX_TIMESTAMP(updated_at) AS version FROM lessons
            WHERE lesson_id = ? AND approval_status = 'PENDING'
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lessonId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? new Preview(row.getString("title"), row.getString("content"),
                    row.getString("cultural_note"), row.getLong("version")) : null;
            }
        }
    }

    public void submit(int instructorId, Submission submission) throws SQLException {
        save(instructorId, null, 0, submission);
    }

    public boolean revise(int instructorId, int lessonId, long version, Submission submission) throws SQLException {
        return save(instructorId, lessonId, version, submission);
    }

    public Revision findEditable(int instructorId, int lessonId) throws SQLException {
        String sql = """
            SELECT l.title, l.language, l.proficiency_level, l.content, l.cultural_note, l.approval_status,
                   q.question_text, q.option_a, q.option_b, q.option_c, q.option_d, q.correct_option, q.explanation,
                   UNIX_TIMESTAMP(l.updated_at) AS version
            FROM lessons l LEFT JOIN quizzes z ON z.lesson_id = l.lesson_id
            LEFT JOIN questions q ON q.question_id = (SELECT MIN(question_id) FROM questions WHERE quiz_id = z.quiz_id)
            WHERE l.lesson_id = ? AND l.instructor_id = ? AND l.approval_status <> 'PENDING'
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lessonId);
            statement.setInt(2, instructorId);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return null;
                List<String> options = List.of(text(row, "option_a"), text(row, "option_b"),
                    text(row, "option_c"), text(row, "option_d"));
                return new Revision(row.getString("approval_status"), row.getLong("version"), new Submission(row.getString("title"),
                    row.getString("language"), row.getString("proficiency_level"), row.getString("content"),
                    text(row, "cultural_note"), text(row, "question_text"), options,
                    text(row, "correct_option"), text(row, "explanation")));
            }
        }
    }

    private String text(ResultSet row, String column) throws SQLException {
        String value = row.getString(column);
        return value == null ? "" : value;
    }

    private boolean save(int instructorId, Integer lessonId, long version, Submission submission) throws SQLException {
        String lessonSql = """
            INSERT INTO lessons(title, language, proficiency_level, content, cultural_note, instructor_id, approval_status)
            VALUES (?, ?, ?, ?, ?, ?, 'PENDING')
            """;
        String revisionSql = """
            UPDATE lessons SET title = ?, language = ?, proficiency_level = ?, content = ?, cultural_note = ?,
                approval_status = 'PENDING', updated_at = GREATEST(CURRENT_TIMESTAMP, updated_at + INTERVAL 1 SECOND)
            WHERE instructor_id = ? AND lesson_id = ? AND approval_status <> 'PENDING' AND UNIX_TIMESTAMP(updated_at) = ?
            """;
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement lesson = connection.prepareStatement(
                    lessonId == null ? lessonSql : revisionSql, Statement.RETURN_GENERATED_KEYS)) {
                lesson.setString(1, submission.title());
                lesson.setString(2, submission.language());
                lesson.setString(3, submission.level());
                lesson.setString(4, submission.story());
                lesson.setString(5, submission.culturalNote());
                lesson.setInt(6, instructorId);
                if (lessonId == null) {
                    lessonId = insertAndGetId(lesson);
                } else {
                    lesson.setInt(7, lessonId);
                    lesson.setLong(8, version);
                    if (lesson.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }
                saveQuiz(connection, lessonId, submission);
                connection.commit();
                return true;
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

    private void saveQuiz(Connection connection, int lessonId, Submission submission) throws SQLException {
        String quizSql = """
            INSERT INTO quizzes(lesson_id, title) VALUES (?, ?)
            ON DUPLICATE KEY UPDATE title = ?
            """;
        try (PreparedStatement quiz = connection.prepareStatement(quizSql)) {
            quiz.setInt(1, lessonId);
            quiz.setString(2, submission.title());
            quiz.setString(3, submission.title());
            quiz.executeUpdate();
        }
        int quizId;
        Integer questionId;
        String find = """
            SELECT z.quiz_id, (SELECT MIN(question_id) FROM questions WHERE quiz_id = z.quiz_id) AS question_id
            FROM quizzes z WHERE z.lesson_id = ?
            """;
        try (PreparedStatement quiz = connection.prepareStatement(find)) {
            quiz.setInt(1, lessonId);
            try (ResultSet row = quiz.executeQuery()) {
                if (!row.next()) throw new SQLException("Quiz not found after saving.");
                quizId = row.getInt("quiz_id");
                questionId = row.getObject("question_id", Integer.class);
            }
        }
        String insert = """
            INSERT INTO questions(question_text, option_a, option_b, option_c, option_d, correct_option, explanation, quiz_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        String update = """
            UPDATE questions SET question_text = ?, option_a = ?, option_b = ?, option_c = ?, option_d = ?,
                correct_option = ?, explanation = ? WHERE question_id = ?
            """;
        try (PreparedStatement question = connection.prepareStatement(questionId == null ? insert : update)) {
            question.setString(1, submission.question());
            for (int i = 0; i < submission.options().size(); i++) {
                question.setString(i + 2, submission.options().get(i));
            }
            question.setString(6, submission.answer());
            question.setString(7, submission.explanation());
            question.setInt(8, questionId == null ? quizId : questionId);
            question.executeUpdate();
        }
    }

    public boolean review(int lessonId, long version, boolean approve) throws SQLException {
        String sql = """
            UPDATE lessons SET approval_status = ?, updated_at = GREATEST(CURRENT_TIMESTAMP, updated_at + INTERVAL 1 SECOND)
            WHERE lesson_id = ? AND approval_status = 'PENDING' AND UNIX_TIMESTAMP(updated_at) = ?
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, approve ? "APPROVED" : "REJECTED");
            statement.setInt(2, lessonId);
            statement.setLong(3, version);
            return statement.executeUpdate() == 1;
        }
    }

    private int insertAndGetId(PreparedStatement statement) throws SQLException {
        statement.executeUpdate();
        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (!keys.next()) throw new SQLException("The new record did not return an ID.");
            return keys.getInt(1);
        }
    }
}
