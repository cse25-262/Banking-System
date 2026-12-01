package com.bank.view;

import com.bank.controller.LoginController;
import com.bank.controller.AccountController;
import com.bank.model.Administrator;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView extends Application {
    private LoginController controller;

    @Override
    public void start(Stage stage) {
        controller = new LoginController();
        controller.startMonthlyInterestSchedule();

        Label title = new Label("Banking System");
        Label roleLabel = new Label("Sign in as");
        ComboBox<String> role = new ComboBox<>();
        role.setId("login-role");
        role.getItems().addAll("Customer", "Administrator");
        role.getSelectionModel().selectFirst();

        TextField username = new TextField();
        username.setId("login-username");
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setId("login-password");
        password.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.setId("login-button");
        Label message = new Label();
        message.setId("login-message");

        loginButton.setOnAction(event -> {
            message.setText("");
            if ("Administrator".equals(role.getValue())) {
                Administrator administrator = controller.loginAdministrator(username.getText(), password.getText());
                if (administrator == null) message.setText("Incorrect administrator username or password.");
                else showAdminScreen(stage, administrator);
            } else if (controller.login(username.getText(), password.getText())) {
                showAccountScreen(stage);
            } else {
                message.setText("Incorrect customer username or password.");
            }
        });

        VBox layout = new VBox(15);
        layout.setStyle("-fx-padding: 20;");
        layout.getChildren().addAll(title, roleLabel, role, username, password, loginButton, message);

        stage.setTitle("Banking System Login");
        stage.setScene(new Scene(layout, 350, 250));
        stage.show();
    }

    private void showAccountScreen(Stage stage) {
        AccountController accountController = controller.createAccountController();
        stage.setScene(new Scene(new AccountView(accountController, () -> showLoginScreen(stage)), 560, 760));
        stage.setTitle("Bank Account");
    }

    private void showAdminScreen(Stage stage, Administrator administrator) {
        stage.setScene(new Scene(new AdminView(controller.createAdminController(administrator), () -> showLoginScreen(stage)), 760, 720));
        stage.setTitle("Bank Administration");
    }

    private void showLoginScreen(Stage stage) {
        controller.stopMonthlyInterestSchedule();
        start(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void stop() {
        if (controller != null) controller.stopMonthlyInterestSchedule();
    }
}
