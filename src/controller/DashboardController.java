
package controller;

import application.MainApp;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Account;
import model.BankTransaction;
import service.AtmService;

import java.math.BigDecimal;
import java.util.List;

public class DashboardController {

    public DashboardController(MainApp app, AtmService service,
                               Account account) {

        Label welcome = new Label("Welcome " + account.getCustomerName());
        Label balance = new Label("Balance: $" + account.getBalance());
        Label message = new Label();

        TextField amount = new TextField();
        amount.setPromptText("Enter amount");

        Button deposit = new Button("Deposit");
        Button withdraw = new Button("Withdraw");
        Button refresh = new Button("Refresh Balance");
        Button historyButton = new Button("Transaction History");
        Button logout = new Button("Logout");

        TableView<BankTransaction> table = new TableView<>();

        TableColumn<BankTransaction, String> id = new TableColumn<>("ID");
        id.setCellValueFactory(d ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        String.valueOf(d.getValue().getTransactionId())));

        TableColumn<BankTransaction, String> type = new TableColumn<>("Type");
        type.setCellValueFactory(d ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        d.getValue().getTransactionType()));

        TableColumn<BankTransaction, String> value = new TableColumn<>("Amount");
        value.setCellValueFactory(d ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        d.getValue().getAmount().toString()));

        TableColumn<BankTransaction, String> date = new TableColumn<>("Date");
        date.setCellValueFactory(d ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        d.getValue().getTransactionTime().toString()));

        TableColumn<BankTransaction, String> after =
                new TableColumn<>("Balance After");
        after.setCellValueFactory(d ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        d.getValue().getBalanceAfter().toString()));

        table.getColumns().addAll(id, date, type, value, after);

        deposit.setOnAction(e -> transact("DEPOSIT", service, account,
                amount, balance, message, deposit, withdraw, table));

        withdraw.setOnAction(e -> transact("WITHDRAWAL", service, account,
                amount, balance, message, deposit, withdraw, table));

        refresh.setOnAction(e -> runTask(
                () -> service.getAccount(account.getAccountId()),
                result -> balance.setText("Balance: $" + result.getBalance()),
                message, refresh));

        historyButton.setOnAction(e -> runTask(
                () -> service.getHistory(account.getAccountId()),
                result -> table.getItems().setAll(result),
                message, historyButton));

        logout.setOnAction(e -> app.displayLogin());

        VBox root = new VBox(10, welcome, balance, amount,
                deposit, withdraw, refresh, historyButton,
                new Label("Transaction History"), table,
                message, logout);

        root.setStyle("-fx-padding: 20;");

        app.getWindow().setScene(new Scene(root, 800, 600));
    }

    private void transact(String type, AtmService service, Account account,
                          TextField amount, Label balance, Label message,
                          Button deposit, Button withdraw,
                          TableView<BankTransaction> table) {

        try {
            String input = amount.getText().trim();

            if (!input.matches("\\d+(\\.\\d{1,2})?")) {
                message.setText("Enter a valid positive amount.");
                return;
            }

            BigDecimal value = new BigDecimal(input);

            if (value.compareTo(BigDecimal.ZERO) <= 0 ||
                    value.compareTo(new BigDecimal("9999999999.99")) > 0) {
                message.setText("Invalid amount.");
                return;
            }

            deposit.setDisable(true);
            withdraw.setDisable(true);
            message.setText("Processing...");

            Task<Account> task = new Task<>() {
                protected Account call() throws Exception {
                    if (type.equals("DEPOSIT"))
                        service.deposit(account.getAccountId(), value);
                    else
                        service.withdraw(account.getAccountId(), value);

                    return service.getAccount(account.getAccountId());
                }
            };

            task.setOnSucceeded(e -> {
                balance.setText("Balance: $" + task.getValue().getBalance());
                message.setText("Transaction successful.");
                amount.clear();
                deposit.setDisable(false);
                withdraw.setDisable(false);

                runTask(() -> service.getHistory(account.getAccountId()),
                        result -> table.getItems().setAll(result),
                        message, null);
            });

            task.setOnFailed(e -> {
                message.setText("Transaction failed. Please try again.");
                deposit.setDisable(false);
                withdraw.setDisable(false);
            });

            new Thread(task).start();

        } catch (NumberFormatException e) {
            message.setText("Invalid amount.");
        }
    }

    private <T> void runTask(CheckedOperation<T> operation,
                             java.util.function.Consumer<T> success,
                             Label message, Button button) {

        if (button != null) button.setDisable(true);
        message.setText("Processing...");

        Task<T> task = new Task<>() {
            protected T call() throws Exception {
                return operation.execute();
            }
        };

        task.setOnSucceeded(e -> {
            success.accept(task.getValue());
            message.setText("Operation completed.");
            if (button != null) button.setDisable(false);
        });

        task.setOnFailed(e -> {
            message.setText("Operation failed.");
            if (button != null) button.setDisable(false);
        });

        new Thread(task).start();
    }

    @FunctionalInterface
    private interface CheckedOperation<T> {
        T execute() throws Exception;
    }
}
