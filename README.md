# Banking System (SQLite)

A JavaFX banking assignment demonstrating separate administrator and customer sign-in, JDBC persistence with SQLite, customer registration, account management, balances, deposits, withdrawals, and transaction history.

## Run

Use JDK 25 and Maven, then run `mvn javafx:run` from this directory. On first launch the application creates `data/banking.db`, creates its tables, seeds ten demo customers with one account each, and creates a bootstrap administrator if no administrator exists.

Demo administrator: username `admin`, password `Admin123!`.

Demo customers use the password `Password123`:

- Boitumelo Molefe — `boitumelo.molefe`
- Naledi Kgosidintsi — `naledi.kgosidintsi`
- Kabelo Motsumi — `kabelo.motsumi`
- Masego Dube — `masego.dube`
- Kealeboga Ramoabi — `kealeboga.ramoabi`
- Oarabile Tlhagale — `oarabile.tlhagale`
- Amantle Seretse — `amantle.seretse`
- Tshepo Ndlovu — `tshepo.ndlovu`
- Lesego Mokgosi — `lesego.mokgosi`
- Thato Mooketsi — `thato.mooketsi`

Set `bank.admin.username` and `bank.admin.password` JVM properties before the first launch to choose a different bootstrap administrator. The bootstrap account is created only when the administrator table is empty. Do not use the demo credentials in a real banking environment.

## User flows

- Administrators sign in using the Administrator role. The dashboard registers customer profiles and lists customers and their account counts.
- Customers sign in using the Customer role. They can open an account, select an account, view its balance and transaction history, deposit, and withdraw. Savings accounts reject withdrawals according to the account rules.
- Customers can log out and return to the role-selection screen.

Passwords are stored as salted PBKDF2 hashes. This is a local educational demo, not a production banking system. SQLite stores data in a local file and does not provide the hosted, multi-user controls used by banks.

## Persistence

`DatabaseManager` opens the SQLite JDBC URL `jdbc:sqlite:./data/banking.db` and creates the `customers`, `administrators`, `accounts`, and `transactions` tables. `CustomerDAO`, `AdminDAO`, and `AccountDAO` use prepared statements for persistence. Set the `bank.db.url` system property to use another SQLite file, for example `-Dbank.db.url=jdbc:sqlite:./data/demo.db`.

The former H2 database file is not converted automatically. Back it up and export/import its records separately if they need to be retained.

## Code layout

- `com.bank.view` — JavaFX screens
- `com.bank.controller` — login, account, and administrator UI actions
- `com.bank.service` — banking workflows, business rules, and demo-data initialization
- `com.bank.model` — customers, administrators, accounts, and transactions
- `com.bank.dao` — SQLite reads and writes
- `com.bank.util` — database setup and password hashing

The Maven JavaFX entry point is `com.bank.view.LoginView`.

## Build and run

```powershell
mvn javafx:run
```

The SQLite JDBC driver is provided by the `org.xerial:sqlite-jdbc` Maven dependency. Maven downloads it on the first build.
