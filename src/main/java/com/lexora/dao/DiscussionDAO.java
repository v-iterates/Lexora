package com.lexora.dao;

import com.lexora.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiscussionDAO {
    public record Post(int id, int author, String title, String body) {}

    public List<Post> posts(Integer topic) throws SQLException {
        String filter = topic == null ? "parent_post_id IS NULL" : "parent_post_id = ?";
        String sql = "SELECT post_id, user_id, title, body FROM discussion_posts WHERE " + filter
            + (topic == null ? " ORDER BY post_id DESC" : " ORDER BY post_id");
        List<Post> posts = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (topic != null) statement.setInt(1, topic);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) posts.add(read(rows));
            }
        }
        return posts;
    }

    public Post topic(int topicId) throws SQLException {
        String sql = "SELECT post_id, user_id, title, body FROM discussion_posts WHERE post_id = ? AND parent_post_id IS NULL";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, topicId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? read(row) : null;
            }
        }
    }

    public boolean publish(int userId, Integer topicId, String title, String body) throws SQLException {
        String sql = topicId == null
            ? "INSERT INTO discussion_posts(user_id, body, title) VALUES (?, ?, ?)"
            : """
                INSERT INTO discussion_posts(user_id, body, parent_post_id)
                SELECT ?, ?, post_id FROM discussion_posts WHERE post_id = ? AND parent_post_id IS NULL
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, body);
            if (topicId == null) statement.setString(3, title);
            else statement.setInt(3, topicId);
            return statement.executeUpdate() == 1;
        }
    }

    private Post read(ResultSet row) throws SQLException {
        return new Post(row.getInt("post_id"), row.getInt("user_id"), row.getString("title"), row.getString("body"));
    }
}
