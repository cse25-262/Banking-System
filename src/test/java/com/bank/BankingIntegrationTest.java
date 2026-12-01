package com.bank;

import com.bank.controller.*;
import com.bank.dao.*;
import com.bank.model.*;
import com.bank.service.Bank;
import com.bank.util.DatabaseManager;
import com.bank.view.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BankingIntegrationTest {
    @Test
    void customerCanLogInDepositAndReadUpdatedBalanceFromDatabase() throws Exception {
        String previousUrl = System.getProperty("bank.db.url");
        System.setProperty("bank.db.url", sqliteUrl("banking"));
        try {
            Bank bank = new Bank();
            Customer customer = new Customer("Test", "Customer", "Gaborone", "12345678", "integration-user", "TestPassword1");
            bank.registerCustomer(customer);

            Customer loggedIn = bank.login("integration-user", "TestPassword1");
            assertNotNull(loggedIn);
            Account account = bank.openAccount(loggedIn, AccountType.SAVINGS, 100, "", "");
            AccountController controller = new AccountController(loggedIn, bank);
            controller.selectAccount(account.getAccountNumber());
            assertTrue(controller.deposit("25.50").startsWith("Deposit successful"));

            Account persisted = bank.getAccountDAO().read(account.getAccountNumber());
            assertNotNull(persisted);
            assertEquals(Account.DEFAULT_BRANCH, persisted.getBranch());
            assertEquals(125.50, persisted.getBalance(), 0.0001);
            assertEquals(1, persisted.getTransactions().size());
        } finally {
            if (previousUrl == null) System.clearProperty("bank.db.url");
            else System.setProperty("bank.db.url", previousUrl);
        }
    }

    @Test
    void firstLaunchSeedsTenCustomersWithOneAccountEach() {
        String previousUrl = System.getProperty("bank.db.url");
        System.setProperty("bank.db.url", sqliteUrl("sample-data"));
        try {
            Bank bank = new Bank();

            assertEquals(10, bank.getCustomers().size());
            assertTrue(bank.getCustomers().stream().allMatch(customer -> customer.getAccounts().size() == 1));
            assertNotNull(bank.login("boitumelo.molefe", "Password123"));
        } finally {
            if (previousUrl == null) System.clearProperty("bank.db.url");
            else System.setProperty("bank.db.url", previousUrl);
        }
    }

    @Test
    void existingDatabaseReceivesDefaultBranchColumn() throws Exception {
        String previousUrl = System.getProperty("bank.db.url");
        String url = sqliteUrl("migration");
        System.setProperty("bank.db.url", url);
        try {
            try (Connection connection = DriverManager.getConnection(url); Statement statement = connection.createStatement()) {
                statement.execute("CREATE TABLE accounts (account_number VARCHAR(30) PRIMARY KEY, customer_username VARCHAR(80) NOT NULL, account_type VARCHAR(20) NOT NULL, balance DOUBLE PRECISION NOT NULL, employer_name VARCHAR(150), employer_address VARCHAR(250), last_interest_period CHAR(7))");
                statement.execute("INSERT INTO accounts(account_number, customer_username, account_type, balance) VALUES('LEGACY-1', 'legacy-user', 'SAVINGS', 100)");
            }

            DatabaseManager.initialize();
            try (Connection connection = DatabaseManager.getConnection(); Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT branch FROM accounts WHERE account_number='LEGACY-1'")) {
                assertTrue(result.next());
                assertEquals(Account.DEFAULT_BRANCH, result.getString("branch"));
            }
        } finally {
            if (previousUrl == null) System.clearProperty("bank.db.url");
            else System.setProperty("bank.db.url", previousUrl);
        }
    }

    @Test
    void interestIsPersistedAndCannotBeAppliedTwiceInOneMonth() throws Exception {
        String previousUrl = System.getProperty("bank.db.url");
        System.setProperty("bank.db.url", sqliteUrl("monthly-interest"));
        try {
            Bank bank = new Bank();
            Customer customer = new Customer("Interest", "Test", "Gaborone", "12345678", "interest-user", "TestPassword1");
            bank.registerCustomer(customer);
            Account account = bank.openAccount(customer, AccountType.INVESTMENT, 1000, "", "");

            assertTrue(bank.applyInterest(account));
            assertFalse(bank.applyInterest(account));

            Account persisted = bank.getAccountDAO().read(account.getAccountNumber());
            assertNotNull(persisted);
            assertEquals(1050, persisted.getBalance(), 0.0001);
            assertEquals(1, persisted.getTransactions().size());
            assertEquals(TransactionType.INTEREST, persisted.getTransactions().get(0).getType());
        } finally {
            if (previousUrl == null) System.clearProperty("bank.db.url");
            else System.setProperty("bank.db.url", previousUrl);
        }
    }

    @Test
    void failedTransactionHistoryRewriteRollsBackTheBalanceUpdate() throws Exception {
        String previousUrl = System.getProperty("bank.db.url");
        String url = sqliteUrl("account-rollback");
        System.setProperty("bank.db.url", url);
        try {
            Bank bank = new Bank();
            Customer customer = new Customer("Rollback", "Test", "Gaborone", "12345678", "rollback-user", "TestPassword1");
            bank.registerCustomer(customer);
            Account account = bank.openAccount(customer, AccountType.SAVINGS, 100, "", "");
            account.deposit(25);
            bank.saveAccount(account);

            try (Connection connection = DatabaseManager.getConnection(); Statement statement = connection.createStatement()) {
                statement.execute("CREATE TRIGGER reject_large_transaction BEFORE INSERT ON transactions WHEN NEW.amount >= 30 BEGIN SELECT RAISE(ABORT, 'transaction amount limit'); END");
            }
            account.deposit(50);

            assertThrows(IllegalStateException.class, () -> bank.saveAccount(account));

            Account persisted = bank.getAccountDAO().read(account.getAccountNumber());
            assertNotNull(persisted);
            assertEquals(125, persisted.getBalance(), 0.0001);
            assertEquals(1, persisted.getTransactions().size());
            assertEquals(25, persisted.getTransactions().get(0).getAmount(), 0.0001);
        } finally {
            if (previousUrl == null) System.clearProperty("bank.db.url");
            else System.setProperty("bank.db.url", previousUrl);
        }
    }

    private static String sqliteUrl(String name) {
        return "jdbc:sqlite:target/test-databases/" + name + "-" + UUID.randomUUID() + ".db";
    }
}
