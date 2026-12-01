package com.bank.controller;

import com.bank.model.*;
import com.bank.service.Bank;
import java.util.List;

/** Actions available only after a valid administrator login. */
public class AdminController {
    private final Administrator administrator;
    private final Bank bank;

    public AdminController(Administrator administrator, Bank bank) {
        if (administrator == null || bank == null) throw new IllegalArgumentException("Administrator session is required.");
        this.administrator = administrator;
        this.bank = bank;
    }

    public String getAdministratorName() { return administrator.getUsername(); }
    public List<Customer> getCustomers() { return bank.getCustomers(); }

    public String registerCustomer(String firstName, String surname, String address, String phone,
                                  String username, String temporaryPassword) {
        Customer customer = new Customer(firstName, surname, address, phone, username, temporaryPassword);
        bank.registerCustomer(customer);
        return "Customer registered. Give them their username and temporary password securely.";
    }
}
