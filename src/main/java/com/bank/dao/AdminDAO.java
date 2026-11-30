package com.bank.dao;

import com.bank.model.*;
import com.bank.util.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Persists administrator login credentials separately from customer credentials. */
public class AdminDAO {
    public AdminDAO() { DatabaseManager.initialize(); }

    public void ensureBootstrapAdministrator() throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement count = connection.prepareStatement("SELECT COUNT(*) FROM administrators");
             ResultSet result = count.executeQuery()) {
            if (result.next() && result.getInt(1) > 0) return;
        }
        String username = System.getProperty("bank.admin.username", "admin");
        String password = System.getProperty("bank.admin.password", "Admin123!");
        Administrator bootstrap = Administrator.create(username, password);
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT OR IGNORE INTO administrators(username,password_hash) VALUES(?,?)")) {
            insert.setString(1, bootstrap.getUsername());
            insert.setString(2, bootstrap.passwordHashForPersistence());
            insert.executeUpdate();
        }
    }

    public Administrator authenticate(String username, String password) throws SQLException {
        if (username == null || password == null) return null;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement query = connection.prepareStatement("SELECT username,password_hash FROM administrators WHERE username=?")) {
            query.setString(1, username.trim());
            try (ResultSet result = query.executeQuery()) {
                if (!result.next()) return null;
                Administrator admin = Administrator.fromStored(result.getString("username"), result.getString("password_hash"));
                return admin.checkPassword(password) ? admin : null;
            }
        }
    }

    public void create(Administrator administrator) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement insert = connection.prepareStatement("INSERT INTO administrators(username,password_hash) VALUES(?,?)")) {
            insert.setString(1, administrator.getUsername());
            insert.setString(2, administrator.passwordHashForPersistence());
            insert.executeUpdate();
        }
    }
}
