package com.bank.view;

import com.bank.controller.AdminController;
import com.bank.model.Customer;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class AdminView extends VBox {
    public AdminView(AdminController controller, Runnable onLogout) {
        setSpacing(14);
        setPadding(new Insets(20));

        Label title = new Label("Administrator dashboard — " + controller.getAdministratorName());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label section = new Label("Register a customer");
        section.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField firstName = new TextField(); firstName.setPromptText("First name"); firstName.setId("admin-first-name");
        TextField surname = new TextField(); surname.setPromptText("Surname"); surname.setId("admin-surname");
        TextField address = new TextField(); address.setPromptText("Residential address"); address.setId("admin-address");
        TextField phone = new TextField(); phone.setPromptText("Phone number"); phone.setId("admin-phone");
        TextField username = new TextField(); username.setPromptText("Customer username"); username.setId("admin-customer-username");
        PasswordField password = new PasswordField(); password.setPromptText("Temporary password"); password.setId("admin-customer-password");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(9);
        form.addRow(0, new Label("First name"), firstName, new Label("Surname"), surname);
        form.addRow(1, new Label("Address"), address, new Label("Phone"), phone);
        form.addRow(2, new Label("Username"), username, new Label("Temporary password"), password);

        Button register = new Button("Register customer"); register.setId("admin-register-customer");
        Label status = new Label(); status.setId("admin-message");

        TableView<Customer> customers = new TableView<>();
        customers.setId("admin-customer-list");
        TableColumn<Customer, String> userColumn = new TableColumn<>("Username");
        userColumn.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(cell.getValue().getUsername()));
        TableColumn<Customer, String> nameColumn = new TableColumn<>("Customer");
        nameColumn.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(cell.getValue().getFirstName() + " " + cell.getValue().getSurname()));
        TableColumn<Customer, String> accountColumn = new TableColumn<>("Accounts");
        accountColumn.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyStringWrapper(Integer.toString(cell.getValue().getAccounts().size())));
        customers.getColumns().addAll(userColumn, nameColumn, accountColumn);
        userColumn.setPrefWidth(170); nameColumn.setPrefWidth(260); accountColumn.setPrefWidth(100);
        customers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        customers.setItems(FXCollections.observableArrayList(controller.getCustomers()));
        customers.setPrefHeight(360);

        register.setOnAction(event -> {
            try {
                String result = controller.registerCustomer(firstName.getText(), surname.getText(), address.getText(),
                    phone.getText(), username.getText(), password.getText());
                status.setText(result);
                customers.setItems(FXCollections.observableArrayList(controller.getCustomers()));
                firstName.clear(); surname.clear(); address.clear(); phone.clear(); username.clear(); password.clear();
            } catch (IllegalArgumentException | IllegalStateException e) {
                status.setText(e.getMessage() == null ? "Could not register this customer." : e.getMessage());
            }
        });

        Button logout = new Button("Log out"); logout.setId("admin-logout"); logout.setOnAction(event -> onLogout.run());
        getChildren().addAll(title, section, form, register, status, new Label("Customer register"), customers, logout);
    }
}
