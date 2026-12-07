
package controller;

import application.MainApp;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Account;
import service.AtmService;

public class LoginController {

    public LoginController(MainApp app, AtmService service) {

        TextField accountNumber = new TextField();
        accountNumber.setPromptText("Account Number");
        accountNumber.setMaxWidth(280);

        PasswordField pin = new PasswordField();
        pin.setPromptText("PIN");
        pin.setMaxWidth(280);

        Button loginButton = new Button("Login");
        Label message = new Label();

        loginButton.setOnAction(event -> {

            String number = accountNumber.getText().trim();
            String password = pin.getText();

            if (number.isEmpty() || password.isEmpty()) {
                message.setText("Please enter both fields.");
                return;
            }

            loginButton.setDisable(true);
            message.setText("Checking account...");

            Task<Account> task = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    return service.login(number, password);
                }
            };

            task.setOnSucceeded(e -> {
                loginButton.setDisable(false);

                if (task.getValue() != null) {
                    pin.clear();
                    app.displayAccountScreen(task.getValue());
                } else {
                    message.setText("Invalid account number or PIN.");
                    pin.clear();
                }
            });

            task.setOnFailed(e -> {
                loginButton.setDisable(false);
                message.setText("Database connection failed.");
            });

            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
        });

        Label heading = new Label("CAMPUS BANK");
        Label subtitle = new Label("ATM Banking Simulator");

        VBox layout = new VBox(15,
                heading,
                subtitle,
                accountNumber,
                pin,
                loginButton,
                message
        );

        layout.setAlignment(Pos.CENTER);
        layout.setMaxWidth(330);
        layout.setStyle("-fx-padding: 25;");

        StackPane root = new StackPane(layout);
        root.setStyle("-fx-background-color: #f2f4f7;");

        app.getWindow().setScene(new Scene(root, 450, 350));
        app.getWindow().centerOnScreen();
    }
}
