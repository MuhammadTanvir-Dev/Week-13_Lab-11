
package application;

import controller.LoginController;
import controller.DashboardController;
import javafx.application.Application;
import javafx.stage.Stage;
import model.Account;
import service.AtmService;

public class MainApp extends Application {

    private Stage window;
    private final AtmService bankingService = new AtmService();

    @Override
    public void start(Stage stage) {

        window = stage;

        window.setTitle("Campus Bank ATM");
        window.setResizable(false);

        displayLogin();

        window.show();
        window.centerOnScreen();
    }

    public void displayLogin() {

        new LoginController(this, bankingService);
    }

    public void displayAccountScreen(Account account) {

        new DashboardController(this, bankingService, account);
    }

    public Stage getWindow() {
        return window;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
