package com.lexora.dao;

import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ParagraphHelpDAO {
    public Map<Integer, String> findByLesson(int lessonId) throws SQLException {
        String sql = "SELECT paragraph_number, english_text FROM paragraph_help WHERE lesson_id = ?";
        Map<Integer, String> meanings = new HashMap<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lessonId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    meanings.put(rows.getInt("paragraph_number"), rows.getString("english_text"));
                }
            }
        }
        return meanings;
    }
}
