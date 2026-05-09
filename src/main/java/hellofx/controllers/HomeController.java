    package hellofx.controllers;

    import java.util.Optional;

import hellofx.App;
import hellofx.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.StackPane;

    public class HomeController {

        @FXML private StackPane contentArea;
        @FXML private Button pendingButton;

        private Node homeContent;
        private static HomeController instance;
public static HomeController getInstance() {
    return instance;
}
        public HomeController() { instance = this; }

        

        

    private void loadPage(String fxml) {
    try {
        String path = "/hellofx/" + fxml;
        java.net.URL url = getClass().getResource(path);
        System.out.println("Trying path: " + path);
        System.out.println("Resolved URL: " + url);
        Node page = FXMLLoader.load(url);
        contentArea.getChildren().setAll(page);
    } catch(Exception e) {
        System.err.println("Failed: " + e.getMessage());
        e.printStackTrace();
    }
}

      

@FXML
public void initialize() {
    updatePendingButton();
    // Save the home content AFTER it's loaded
    if (!contentArea.getChildren().isEmpty()) {
        homeContent = contentArea.getChildren().get(0);
    }
}

public void goHome() {
    if (Session.isAdmin()) {
        try {
            App.loadScene("adminHome.fxml");
            return;
        } catch (Exception e) {
            System.err.println("HomeController: Failed to load adminHome.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    } else {
        // If user is not admin, load the regular home page
        try {
            App.loadScene("home.fxml");
            return;
        } catch (Exception e) {
            System.err.println("HomeController: Failed to load home.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }
    if (homeContent != null) {
        contentArea.getChildren().setAll(homeContent); // restores normal home screen as fallback
    }
}

public void loadConfirm() {
    loadPage("confirm.fxml"); 
}

        @FXML public void goToReport() { loadPage("report.fxml"); }
        @FXML public void goToView() { loadPage("view.fxml"); }
        @FXML public void goToNotifications() { loadPage("notifications_tab.fxml"); }
        @FXML public void goToRetrieval() { loadPage("retrieval.fxml"); }
        @FXML public void goToPending() {
            if(Session.isAdmin()) loadPage("admin.fxml");
            else loadPage("pending.fxml");
        }

        private void updatePendingButton() {
            if(pendingButton != null){
                if(Session.isAdmin()){
                    pendingButton.setText("Admin Approval");
                    pendingButton.setStyle("-fx-background-color: transparent; -fx-text-fill: gold;");
                } else {
                    pendingButton.setText("Pending Items");
                    pendingButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white;");
                }
            }
        }

        public static void refreshAdmin() { if(instance != null) instance.updatePendingButton(); }
        public static void openNotifications() { if(instance != null) instance.goToNotifications(); }

        @FXML public void showAccountChoice() {
            Alert modeChoice = new Alert(Alert.AlertType.CONFIRMATION);
            modeChoice.setTitle("Continue as");
            modeChoice.setHeaderText("Choose how to continue");
            modeChoice.setContentText("Continue as admin or continue as user?");

            ButtonType adminType = new ButtonType("Admin");
            ButtonType userType = new ButtonType("User");
            ButtonType cancelType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
            modeChoice.getButtonTypes().setAll(adminType, userType, cancelType);

            Optional<ButtonType> result = modeChoice.showAndWait();
            if (result.isEmpty() || result.get() == cancelType) {
                return;
            }

            if (result.get() == adminType) {
                loginAsAdmin();
            } else {
                Session.setAdmin(false);
                refreshAdmin();
                goHome();
            }
        }

        private void loginAsAdmin() {
            TextInputDialog passwordDialog = new TextInputDialog();
            passwordDialog.setTitle("Admin Login");
            passwordDialog.setHeaderText("Admin access requires a password");
            passwordDialog.setContentText("Password:");

            Optional<String> passwordResult = passwordDialog.showAndWait();
            if (passwordResult.isPresent() && "030194".equals(passwordResult.get())) {
                Session.setAdmin(true);
                refreshAdmin();
                try {
                    App.loadScene("adminHome.fxml");
                } catch (Exception e) {
                    System.err.println("HomeController: Failed to load adminHome.fxml after admin login: " + e.getMessage());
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

        @FXML
        public void goToAdminApproval() {
            try {
                App.loadScene("admin.fxml");
            } catch (Exception e) {
                System.err.println("HomeController: Failed to load admin.fxml: " + e.getMessage());
                e.printStackTrace();
            }
        }

        @FXML
        public void goToAdminRetrieve() {
            try {
                App.loadScene("adminRetrieve.fxml");
            } catch (Exception e) {
                System.err.println("HomeController: Failed to load adminRetrieve.fxml: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    