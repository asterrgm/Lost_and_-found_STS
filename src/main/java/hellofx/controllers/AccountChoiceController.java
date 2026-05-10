package hellofx.controllers;

import java.util.Optional;

import hellofx.App;
import hellofx.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

public class AccountChoiceController {

    @FXML private Button userButton;

    @FXML
    public void continueAsUser() {
        Session.setAdmin(false);
        HomeController.refreshAdmin();
        closeDialog();
        try {
            App.loadScene("home.fxml");
        } catch (Exception e) {
            System.err.println("AccountChoiceController: Failed to load home.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void continueAsAdmin() {
        showAdminLoginDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) userButton.getScene().getWindow();
        stage.close();
    }

    private void showAdminLoginDialog() {
        TextInputDialog passwordDialog = new TextInputDialog();
        passwordDialog.setTitle("Admin Login");
        passwordDialog.setHeaderText("Admin access requires a password");
        passwordDialog.setContentText("Password:");

        Optional<String> passwordResult = passwordDialog.showAndWait();
        if (passwordResult.isPresent() && "030194".equals(passwordResult.get())) {
            Session.setAdmin(true);
            HomeController.refreshAdmin();
            closeDialog();
            try {
                App.loadScene("adminHome.fxml");
            } catch (Exception e) {
                System.err.println("AccountChoiceController: Failed to load adminHome.fxml: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Access denied");
            error.setHeaderText("Admin login failed");
            error.setContentText("Incorrect password or login cancelled.");
            error.showAndWait();
        }
    }
}


