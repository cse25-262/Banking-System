package com.bank.dao;

import com.bank.model.*;
import com.bank.util.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    public CustomerDAO() { DatabaseManager.initialize(); }

    public void create(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers(username,first_name,surname,address,phone_number,password_hash) VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, customer); p.executeUpdate();
        }
    }

    public Customer read(String username) throws SQLException {
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement p = c.prepareStatement("SELECT * FROM customers WHERE username=?")) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) { return r.next() ? map(r) : null; }
        }
    }

    public List<Customer> readAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM customers ORDER BY username")) {
            while (r.next()) list.add(map(r));
        }
        return list;
    }

    public void update(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET first_name=?,surname=?,address=?,phone_number=?,password_hash=? WHERE username=?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, customer.getFirstName()); p.setString(2, customer.getSurname()); p.setString(3, customer.getAddress());
            p.setString(4, customer.getPhoneNumber()); p.setString(5, customer.passwordForPersistence()); p.setString(6, customer.getUsername());
            p.executeUpdate();
        }
    }

    /** Updates only a known original demo contact, preserving any user-edited number. */
    public void updateSeedPhoneNumber(String username, String expectedPhoneNumber, String phoneNumber) throws SQLException {
        String sql = "UPDATE customers SET phone_number=? WHERE username=? AND phone_number=?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, phoneNumber);
            p.setString(2, username);
            p.setString(3, expectedPhoneNumber);
            p.executeUpdate();
        }
    }

    /** Renames only an untouched placeholder demo row and carries its accounts to the new username. */
    public void renameSeedCustomer(String oldUsername, String newUsername, String expectedFirstName,
                                   String expectedSurname, String firstName, String surname) throws SQLException {
        try (Connection c = DatabaseManager.getConnection()) {
            try (Statement statement = c.createStatement()) {
                statement.execute("PRAGMA foreign_keys = OFF");
            }
            c.setAutoCommit(false);
            try {
                try (PreparedStatement current = c.prepareStatement("SELECT first_name,surname FROM customers WHERE username=?")) {
                    current.setString(1, oldUsername);
                    try (ResultSet result = current.executeQuery()) {
                        if (!result.next()
                                || !expectedFirstName.equals(result.getString("first_name"))
                                || !expectedSurname.equals(result.getString("surname"))) {
                            c.rollback();
                            return;
                        }
                    }
                }
                try (PreparedStatement collision = c.prepareStatement("SELECT 1 FROM customers WHERE username=?")) {
                    collision.setString(1, newUsername);
                    try (ResultSet result = collision.executeQuery()) {
                        if (result.next()) throw new SQLException("Cannot rename demo customer because username already exists: " + newUsername);
                    }
                }
                try (PreparedStatement updateAccounts = c.prepareStatement("UPDATE accounts SET customer_username=? WHERE customer_username=?")) {
                    updateAccounts.setString(1, newUsername);
                    updateAccounts.setString(2, oldUsername);
                    updateAccounts.executeUpdate();
                }
                try (PreparedStatement updateCustomer = c.prepareStatement("UPDATE customers SET username=?,first_name=?,surname=? WHERE username=?")) {
                    updateCustomer.setString(1, newUsername);
                    updateCustomer.setString(2, firstName);
                    updateCustomer.setString(3, surname);
                    updateCustomer.setString(4, oldUsername);
                    if (updateCustomer.executeUpdate() != 1) throw new SQLException("Demo customer was not renamed: " + oldUsername);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException rollbackFailure) { e.addSuppressed(rollbackFailure); }
                throw e;
            }
        }
    }

    public void delete(String username) throws SQLException {
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM customers WHERE username=?")) {
            p.setString(1, username); p.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT COUNT(*) FROM customers")) { r.next(); return r.getInt(1); }
    }

    private static void bind(PreparedStatement p, Customer c) throws SQLException {
        p.setString(1,c.getUsername()); p.setString(2,c.getFirstName()); p.setString(3,c.getSurname());
        p.setString(4,c.getAddress()); p.setString(5,c.getPhoneNumber()); p.setString(6,c.passwordForPersistence());
    }
    private static Customer map(ResultSet r) throws SQLException {
        return Customer.fromStored(r.getString("first_name"), r.getString("surname"), r.getString("address"), r.getString("phone_number"), r.getString("username"), r.getString("password_hash"));
    }
}
