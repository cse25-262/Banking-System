package com.bank.service;

import com.bank.dao.*;
import com.bank.model.*;
import java.sql.SQLException;

public final class SampleData {
    private static final String[][] DEMO_CUSTOMERS = {
        {"Boitumelo", "Molefe", "boitumelo.molefe"},
        {"Naledi", "Kgosidintsi", "naledi.kgosidintsi"},
        {"Kabelo", "Motsumi", "kabelo.motsumi"},
        {"Masego", "Dube", "masego.dube"},
        {"Kealeboga", "Ramoabi", "kealeboga.ramoabi"},
        {"Oarabile", "Tlhagale", "oarabile.tlhagale"},
        {"Amantle", "Seretse", "amantle.seretse"},
        {"Tshepo", "Ndlovu", "tshepo.ndlovu"},
        {"Lesego", "Mokgosi", "lesego.mokgosi"},
        {"Thato", "Mooketsi", "thato.mooketsi"}
    };
    private static final String[] DEMO_PHONE_NUMBERS = {
        "+267 71248396", "+267 72695184", "+267 73920467", "+267 74831625", "+267 75380714",
        "+267 76412958", "+267 77835026", "+267 78564293", "+267 79251638", "+267 70693841"
    };

    private SampleData() { }

    public static void insertTenRecords(CustomerDAO customers, AccountDAO accounts) throws SQLException {
        if (customers.count() > 0) {
            migratePlaceholderCustomers(customers);
            return;
        }
        for (int i = 1; i <= 10; i++) {
            String suffix = String.format("%02d", i);
            String[] details = DEMO_CUSTOMERS[i - 1];
            Customer customer = new Customer(details[0], details[1], "Gaborone", DEMO_PHONE_NUMBERS[i - 1], details[2], "Password123");
            customers.create(customer);
            Account account = switch (i % 3) {
                case 0 -> new SavingsAccount("S" + suffix, 1000 + i * 100);
                case 1 -> new InvestmentAccount("I" + suffix, 500 + i * 100);
                default -> new ChequeAccount("C" + suffix, 200 + i * 50, "Sample Employer", "Gaborone");
            };
            accounts.create(customer.getUsername(), account);
        }
    }

    private static void migratePlaceholderCustomers(CustomerDAO customers) throws SQLException {
        for (int i = 1; i <= DEMO_CUSTOMERS.length; i++) {
            String suffix = String.format("%02d", i);
            String[] details = DEMO_CUSTOMERS[i - 1];
            customers.renameSeedCustomer("sample" + suffix, details[2], "Sample", "Customer" + suffix, details[0], details[1]);
            customers.updateSeedPhoneNumber(details[2], "+267 700000" + suffix, DEMO_PHONE_NUMBERS[i - 1]);
        }
    }
}
