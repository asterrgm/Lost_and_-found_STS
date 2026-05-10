    package hellofx.controllers;

    import hellofx.App;
import hellofx.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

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
        }
    } else {
        // If user is not admin, load the regular home page
        try {
            App.loadScene("home.fxml");
            return;
        } catch (Exception e) {
            System.err.println("HomeController: Failed to load home.fxml: " + e.getMessage());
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
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/hellofx/accountChoice.fxml"));
                javafx.scene.Parent root = loader.load();
                
                Stage dialog = new Stage();
                dialog.setTitle("Choose Account Type");
                dialog.initModality(Modality.APPLICATION_MODAL);
                dialog.initOwner(contentArea.getScene().getWindow());
                
                Scene scene = new Scene(root, 650, 480);
                dialog.setScene(scene);
                dialog.setResizable(false);
                dialog.showAndWait();
            } catch (Exception e) {
                System.err.println("HomeController: Failed to load accountChoice.fxml: " + e.getMessage());
            }
        }

        @FXML
        public void goToAdminApproval() {
            try {
                App.loadScene("admin.fxml");
            } catch (Exception e) {
                System.err.println("HomeController: Failed to load admin.fxml: " + e.getMessage());
            }
        }

        @FXML
        public void goToAdminRetrieve() {
            try {
                App.loadScene("adminRetrieve.fxml");
            } catch (Exception e) {
                System.err.println("HomeController: Failed to load adminRetrieve.fxml: " + e.getMessage());
            }
        }
    }

    