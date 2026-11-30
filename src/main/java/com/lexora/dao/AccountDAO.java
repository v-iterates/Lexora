package com.lexora.dao;

import com.lexora.model.UserAccount;
import com.lexora.model.UserAccount.Role;
import com.lexora.util.DBConnection;
import com.lexora.util.Passwords;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountDAO {
    public record ManagedUser(int id, String name, String email, Role role, boolean active) {}
    // Use a fixed dummy record to also spend time checking an unknown account.
    private static final String DUMMY_HASH = Passwords.hash("unused");

    public boolean register(String name, String email, String password) throws SQLException {
        return create(name, email, password, Role.LEARNER);
    }

    public boolean create(String name, String email, String password, Role role) throws SQLException {
        String sql = "INSERT INTO users(full_name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        String hash = Passwords.hash(password);
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, hash);
            statement.setString(4, role.name());
            statement.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException ex) {
            if (ex.getErrorCode() == 1062) return false;
            throw ex;
        }
    }

    public List<ManagedUser> listUsers() throws SQLException {
        String sql = "SELECT user_id, full_name, email, role, is_active FROM users ORDER BY full_name, user_id";
        List<ManagedUser> users = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                users.add(new ManagedUser(rows.getInt("user_id"), rows.getString("full_name"),
                    rows.getString("email"), Role.valueOf(rows.getString("role")), rows.getBoolean("is_active")));
            }
        }
        return users;
    }

    public boolean update(int id, String name, String email, Role role, boolean active) throws SQLException {
        String sql = """
            UPDATE users SET full_name = ?, email = ?, role = ?, is_active = ?
            WHERE user_id = ? AND role <> 'ADMIN'
            """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, role.name());
            statement.setBoolean(4, active);
            statement.setInt(5, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ? AND role <> 'ADMIN'";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    public Optional<UserAccount> authenticate(String email, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, password_hash, role FROM users WHERE email = ? AND is_active";
        UserAccount account = null;
        String hash = DUMMY_HASH;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet row = statement.executeQuery()) {
                if (row.next()) {
                    account = new UserAccount(row.getInt("user_id"), row.getString("full_name"),
                        Role.valueOf(row.getString("role")));
                    hash = row.getString("password_hash");
                }
            }
        }
        return Passwords.matches(password, hash) ? Optional.ofNullable(account) : Optional.empty();
    }

    public boolean hasActiveRole(int userId, Role role) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND role = ? AND is_active";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, role.name());
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }
}
