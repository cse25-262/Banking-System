package com.bank.model;

import com.bank.util.PasswordHasher;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private final String firstName, surname, address, phoneNumber, username;
    private final String passwordHash;
    private final List<Account> accounts = new ArrayList<>();

    public Customer(String firstName, String surname, String address, String phoneNumber, String username, String password) {
        if (firstName == null || firstName.isBlank() || surname == null || surname.isBlank()) throw new IllegalArgumentException("First name and surname are required.");
        if (username == null || username.isBlank() || password == null || password.isBlank()) throw new IllegalArgumentException("Username and password are required.");
        this.firstName = firstName;
        this.surname = surname;
        this.address = address == null ? "" : address;
        this.phoneNumber = phoneNumber == null ? "" : phoneNumber;
        this.username = username;
        this.passwordHash = PasswordHasher.createHash(password);
    }

    private Customer(String firstName, String surname, String address, String phoneNumber, String username, String passwordHash, boolean stored) {
        this.firstName = firstName; this.surname = surname; this.address = address == null ? "" : address;
        this.phoneNumber = phoneNumber == null ? "" : phoneNumber; this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getUsername() { return username; }
    public boolean checkPassword(String attempt) { return PasswordHasher.matches(passwordHash, attempt); }
    public String passwordForPersistence() { return passwordHash; }
    public static Customer fromStored(String firstName, String surname, String address, String phoneNumber, String username, String storedPassword) {
        if (storedPassword == null || storedPassword.split("\\.", 2).length != 2) throw new IllegalArgumentException("Stored password data is invalid.");
        return new Customer(firstName, surname, address, phoneNumber, username, storedPassword, true);
    }
    public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }
    public void addAccount(Account account) {
        if (account == null) throw new IllegalArgumentException("Account is required.");
        accounts.add(account);
    }
}
