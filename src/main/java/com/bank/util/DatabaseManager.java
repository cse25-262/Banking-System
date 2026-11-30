package com.bank.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.io.IOException;
import java.nio.file.Path;

public final class DatabaseManager {
    private static final String DEFAULT_URL = "jdbc:sqlite:./data/banking.db";
    private DatabaseManager() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getProperty("bank.db.url", DEFAULT_URL);
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
        return connection;
    }

    public static void initialize() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS customers (username TEXT PRIMARY KEY COLLATE NOCASE, first_name TEXT NOT NULL, surname TEXT NOT NULL, address TEXT, phone_number TEXT, password_hash TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS accounts (account_number TEXT PRIMARY KEY, customer_username TEXT NOT NULL COLLATE NOCASE, account_type TEXT NOT NULL CHECK(account_type IN ('SAVINGS','INVESTMENT','CHEQUE')), balance REAL NOT NULL CHECK(balance >= 0), branch TEXT NOT NULL DEFAULT 'Gaborone', employer_name TEXT, employer_address TEXT, last_interest_period TEXT, FOREIGN KEY (customer_username) REFERENCES customers(username) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS transactions (transaction_id INTEGER PRIMARY KEY AUTOINCREMENT, account_number TEXT NOT NULL, transaction_type TEXT NOT NULL, amount REAL NOT NULL CHECK(amount > 0), description TEXT, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS administrators (username TEXT PRIMARY KEY COLLATE NOCASE, password_hash TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)"
        };
        String url = System.getProperty("bank.db.url", DEFAULT_URL);
        try {
            ensureParentDirectory(url);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create the banking data directory.", e);
        }
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : ddl) statement.execute(sql);
            ensureColumn(connection, "accounts", "branch", "TEXT NOT NULL DEFAULT 'Gaborone'");
            ensureColumn(connection, "accounts", "last_interest_period", "TEXT");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not initialize the banking database.", e);
        }
    }

    private static void ensureColumn(Connection connection, String table, String column, String definition) throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet columns = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (columns.next()) if (column.equalsIgnoreCase(columns.getString("name"))) return;
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private static void ensureParentDirectory(String url) throws IOException {
        if (!url.startsWith("jdbc:sqlite:")) return;
        String location = url.substring("jdbc:sqlite:".length());
        int query = location.indexOf('?');
        if (query >= 0) location = location.substring(0, query);
        if (location.isBlank() || location.equals(":memory:") || location.startsWith("file:")) return;
        Path parent = Path.of(location).toAbsolutePath().getParent();
        if (parent != null) java.nio.file.Files.createDirectories(parent);
    }
}
