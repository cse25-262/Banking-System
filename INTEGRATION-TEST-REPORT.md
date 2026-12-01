# Integration Test Report

## Current SQLite version

The banking project now stores data in SQLite. Existing integration-test sources were updated to use isolated SQLite database files and the new Java packages.

The project was clean-compiled after the SQLite and package refactors with `mvn -DskipTests test-compile`. The SQLite test suite was not run after those changes, so no pass/fail result is claimed for the current version.

## Historical H2 baseline

The earlier H2 implementation completed an integration run on 19 November 2026 with 9 tests run, 0 failures, 0 errors, and 0 skipped. The headless run discovered 9 tests, passed 8, and skipped the opt-in JavaFX test. These historical results do not verify the SQLite version.

The earlier suite covered account rules, sample data, login, deposits, branch migration, interest persistence, and transaction rollback. The JavaFX test was opt-in and exercised login, account opening, and a deposit through the database layer.

## Run the current suite

From the project root, run `mvn test`. The JavaFX end-to-end test remains opt-in and requires an interactive desktop. In PowerShell, run `mvn '-Dbank.ui.integration=true' test`.
