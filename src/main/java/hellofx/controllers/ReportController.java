package hellofx.controllers;

import java.io.File;

import hellofx.Item;
import hellofx.ItemDAO;
import hellofx.NotificationManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class ReportController {

    @FXML private TextField itemName;
    @FXML private TextField foundBy;
    @FXML private TextField date;
    @FXML private TextArea description;
    @FXML private VBox formArea;
    @FXML private Label fileNameLabel;
    @FXML private Button attachButton;
    @FXML private Label errorLabel;
    
    private String selectedFilePath = null;

    @FXML
    public void chooseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose file or image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
            new FileChooser.ExtensionFilter("Document Files", "*.pdf", "*.doc", "*.docx", "*.txt"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        Stage stage = (Stage) attachButton.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);
        
        if (selectedFile != null) {
            selectedFilePath = selectedFile.getAbsolutePath();
            fileNameLabel.setText("File: " + selectedFile.getName());
        }
    }

    @FXML
    public void submitItem() {
        // Validation: Check if all required fields are filled
        if (itemName.getText().trim().isEmpty() || 
            foundBy.getText().trim().isEmpty() || 
            date.getText().trim().isEmpty() || 
            description.getText().trim().isEmpty()) {
            
            errorLabel.setText("Please fill up all the information");
            errorLabel.setStyle("-fx-text-fill: #E63946; -fx-font-size: 14px; -fx-font-weight: bold;");
            return;
        }
        
        // Clear error message if validation passed
        errorLabel.setText("");
        
        try {
            Item item = new Item(itemName.getText(), foundBy.getText(), date.getText(), description.getText(), selectedFilePath);
            ItemDAO.addItem(item);
            NotificationManager.showNotification("Item submitted for approval");
        } catch (Exception e) { 
            System.err.println("ReportController: DB error: " + e.getMessage());
        }
        showConfirmation();
    }

    private void showConfirmation() {
    
    while (formArea.getChildren().size() > 1) {
        formArea.getChildren().remove(1);
    }

    Label confirmed = new Label("The Item has been reported.");
    confirmed.setStyle("-fx-text-fill: white; -fx-font-size: 40px; -fx-font-weight: bold;");
    Label thanks = new Label("Thank you");
    thanks.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-style: italic;");
    VBox box = new VBox(15, confirmed, thanks);
    box.setAlignment(Pos.CENTER);
    box.setStyle("-fx-background-color:#013D5A; -fx-background-radius:8; -fx-padding:60;");
    box.setPrefHeight(300);
    box.setPrefWidth(900);
    formArea.getChildren().add(box);
}
    @FXML
    public void goHome() {
        HomeController.getInstance().goHome();
    }
}