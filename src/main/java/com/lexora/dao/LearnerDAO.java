package com.lexora.dao;

import com.lexora.model.Learner;
import com.lexora.util.DBConnection;
import com.lexora.util.Passwords;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

public class LearnerDAO {
    // Use a fixed dummy record to also spend time checking an unknown account.
    private static final String DUMMY_HASH = Passwords.hash("unused");

    public boolean register(String name, String email, String password) throws SQLException {
        String sql = "INSERT INTO users(full_name, email, password_hash, role) VALUES (?, ?, ?, 'LEARNER')";
        String hash = Passwords.hash(password);
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, hash);
            statement.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException ex) {
            if (ex.getErrorCode() == 1062) return false;
            throw ex;
        }
    }

    public Optional<Learner> authenticate(String email, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, password_hash FROM users WHERE email = ? AND role = 'LEARNER' AND is_active";
        Learner learner = null;
        String hash = DUMMY_HASH;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet row = statement.executeQuery()) {
                if (row.next()) {
                    learner = new Learner(row.getInt("user_id"), row.getString("full_name"));
                    hash = row.getString("password_hash");
                }
            }
        }
        return Passwords.matches(password, hash) ? Optional.ofNullable(learner) : Optional.empty();
    }
}
