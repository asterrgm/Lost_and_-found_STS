package hellofx.controllers;

import hellofx.App;
import hellofx.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;

public class LoginController {

    @FXML private VBox choiceScreen;
    @FXML private VBox adminPasswordScreen;
    @FXML private PasswordField adminPassword;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        // Initialize with choice screen visible
        choiceScreen.setVisible(true);
        adminPasswordScreen.setVisible(false);
    }

    @FXML
    public void loginAsUser() {
        Session.setAdmin(false);
        try {
            App.loadScene("home.fxml");
        } catch (Exception e) {
            System.err.println("LoginController: Failed to load home.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void showAdminPasswordField() {
        choiceScreen.setVisible(false);
        adminPasswordScreen.setVisible(true);
        adminPassword.clear();
        errorLabel.setText("");
        adminPassword.requestFocus();
    }

    @FXML
    public void loginAsAdmin() {
        String enteredPassword = adminPassword.getText();
        
        if ("030194".equals(enteredPassword)) {
            Session.setAdmin(true);
            adminPassword.clear();
            errorLabel.setText("");
            try {
                App.loadScene("adminHome.fxml");
            } catch (Exception e) {
                System.err.println("LoginController: Failed to load adminHome.fxml: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            adminPassword.clear();
            errorLabel.setText("Incorrect password. Please try again.");
            adminPassword.requestFocus();
        }
    }

    @FXML
    public void backToChoice() {
        adminPassword.clear();
        errorLabel.setText("");
        choiceScreen.setVisible(true);
        adminPasswordScreen.setVisible(false);
    }
}
