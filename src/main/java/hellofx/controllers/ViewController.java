package hellofx.controllers;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import hellofx.Item;
import hellofx.ItemDAO;
import hellofx.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ViewController {

    @FXML private TableView<Item> approvedTable;
    @FXML private TableColumn<Item,String> itemNameColumn;
    @FXML private TableColumn<Item,String> foundByColumn;
    @FXML private TableColumn<Item,String> dateFoundColumn;
    @FXML private TableColumn<Item,String> descriptionColumn;
    @FXML private TableColumn<Item,String> attachmentColumn;
    @FXML private TableColumn<Item, Void> actionColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    
    private SortedList<Item> sortedApprovedItems;
    private FilteredList<Item> approvedItems;
    private boolean sortNameAsc = true;
    private boolean sortFoundByAsc = true;
    private boolean sortDateAsc = true;

    @FXML
    public void handleGoBack(ActionEvent event) {
        HomeController.getInstance().goHome(); 
    }

    @FXML
    public void goToRetrieval(javafx.event.ActionEvent event) {
        HomeController.getInstance().goToRetrieval();
    }

    @FXML
    public void initialize() {
        System.out.println("ViewController: Initializing...");
        try {
            itemNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
            foundByColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFoundBy()));
            dateFoundColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));
            
            // Add description column visible only for admins
            descriptionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));
            descriptionColumn.setVisible(Session.isAdmin());

            addAttachmentColumn();
            addActionColumn();
            actionColumn.setVisible(Session.isAdmin());

            // Add custom comparator for date column to sort chronologically
            dateFoundColumn.setComparator((date1, date2) -> {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate d1 = LocalDate.parse(date1, formatter);
                    LocalDate d2 = LocalDate.parse(date2, formatter);
                    return d2.compareTo(d1);
                } catch (DateTimeParseException e) {
                    return date1.compareTo(date2);
                }
            });

            approvedItems = new FilteredList<>(ItemDAO.getAllItems(), item -> item.isApproved() && !item.getName().isEmpty() && !item.getFoundBy().isEmpty());
            sortedApprovedItems = new SortedList<>(approvedItems);
            approvedTable.setItems(sortedApprovedItems);
            approvedTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            
            // Setup filter options
            filterCombo.setItems(FXCollections.observableArrayList(
                "Item Name", "Date Found", "Found By", "Has Attachment", "No Attachment"
            ));
            filterCombo.setValue("Item Name");
            filterCombo.setOnAction(event -> applyFilters(searchField.getText().toLowerCase()));
            
            System.out.println("ViewController: Loaded " + approvedItems.size() + " approved items");
        } catch (Exception e) {
            System.err.println("ViewController: Error initializing: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to load approved items from database: " + e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String searchText = searchField.getText().toLowerCase();
        applyFilters(searchText);
    }

    @FXML
    public void handleReset() {
        searchField.clear();
        filterCombo.setValue("Item Name");
        applyFilters("");
    }

    private void applyFilters(String searchText) {
        final String filterValue = filterCombo.getValue() == null ? "Item Name" : filterCombo.getValue();

        switch (filterValue) {
            case "Found By" -> sortedApprovedItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
            case "Date Found" -> sortedApprovedItems.setComparator((item1, item2) -> {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate d1 = LocalDate.parse(item1.getDate(), formatter);
                    LocalDate d2 = LocalDate.parse(item2.getDate(), formatter);
                    return d1.compareTo(d2);
                } catch (DateTimeParseException e) {
                    return item1.getDate().compareTo(item2.getDate());
                }
            });
            default -> sortedApprovedItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        }

        approvedItems.setPredicate(item -> {
            boolean matchesSearch = searchText.isEmpty() || item.getName().toLowerCase().contains(searchText) ||
                                     item.getFoundBy().toLowerCase().contains(searchText) ||
                                     item.getDate().toLowerCase().contains(searchText) ||
                                     item.getDescription().toLowerCase().contains(searchText);

            boolean matchesFilter = true;
            if ("Has Attachment".equals(filterValue)) {
                matchesFilter = item.getFileUrl() != null && !item.getFileUrl().isEmpty();
            } else if ("No Attachment".equals(filterValue)) {
                matchesFilter = item.getFileUrl() == null || item.getFileUrl().isEmpty();
            }

            return item.isApproved() && matchesSearch && matchesFilter;
        });
    }

    @FXML
    public void sortByName() {
        System.out.println("ViewController: Sorting by name");
        if (sortNameAsc) {
            sortedApprovedItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        } else {
            sortedApprovedItems.setComparator((item1, item2) -> item2.getName().compareToIgnoreCase(item1.getName()));
        }
        sortNameAsc = !sortNameAsc;
        System.out.println("ViewController: Sort by name completed");
    }

    @FXML
    public void sortByFoundBy() {
        System.out.println("ViewController: Sorting by found by");
        if (sortFoundByAsc) {
            sortedApprovedItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
        } else {
            sortedApprovedItems.setComparator((item1, item2) -> item2.getFoundBy().compareToIgnoreCase(item1.getFoundBy()));
        }
        sortFoundByAsc = !sortFoundByAsc;
        System.out.println("ViewController: Sort by found by completed");
    }

    @FXML
    public void sortByDate() {
        System.out.println("ViewController: Sorting by date");
        if (sortDateAsc) {
            sortedApprovedItems.setComparator((item1, item2) -> {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate d1 = LocalDate.parse(item1.getDate(), formatter);
                    LocalDate d2 = LocalDate.parse(item2.getDate(), formatter);
                    return d1.compareTo(d2);
                } catch (DateTimeParseException e) {
                    return item1.getDate().compareTo(item2.getDate());
                }
            });
        } else {
            sortedApprovedItems.setComparator((item1, item2) -> {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate d1 = LocalDate.parse(item1.getDate(), formatter);
                    LocalDate d2 = LocalDate.parse(item2.getDate(), formatter);
                    return d2.compareTo(d1);
                } catch (DateTimeParseException e) {
                    return item2.getDate().compareTo(item1.getDate());
                }
            });
        }
        sortDateAsc = !sortDateAsc;
        System.out.println("ViewController: Sort by date completed");
    }

    @FXML private void addAttachmentColumn() {
        attachmentColumn.setCellFactory(param -> new TableCell<Item, String>() {
            private final Button openBtn = new Button("View");
            private final Label noAttachmentLabel = new Label("No Attachments");

            {
                openBtn.setStyle("-fx-background-color: #1A4A6B; -fx-text-fill: #000000; -fx-font-weight: normal; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
                openBtn.setOnAction(event -> {
                    Item item = getTableView().getItems().get(getIndex());
                    if (item.getFileUrl() != null && !item.getFileUrl().isEmpty()) {
                        viewItemDetails(item);
                    }
                });
                noAttachmentLabel.setStyle("-fx-text-fill: #000000; -fx-font-weight: normal;");
            }

            @Override
            protected void updateItem(String itemUrl, boolean empty) {
                super.updateItem(itemUrl, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Item currentItem = getTableView().getItems().get(getIndex());
                    if (currentItem.getFileUrl() != null && !currentItem.getFileUrl().isEmpty()) {
                        setGraphic(openBtn);
                    } else {
                        setGraphic(noAttachmentLabel);
                    }
                }
            }
        });
    }

    @FXML private void addActionColumn() {
        actionColumn.setCellFactory(param -> new TableCell<Item, Void>() {
            private final Button removeBtn = new Button("Remove");

            {
                removeBtn.setStyle("-fx-background-color: #8B0000; -fx-text-fill: white; -fx-padding: 6 12 6 12; -fx-font-size: 12px; -fx-cursor: hand;");
                removeBtn.setOnAction(event -> {
                    Item item = getTableView().getItems().get(getIndex());
                    removeItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(removeBtn);
                }
            }
        });
    }

    private void removeItem(Item item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Remove Item");
        alert.setHeaderText("Permanently remove item: " + item.getName() + "?");
        alert.setContentText("This action cannot be undone. The item will be deleted from the system.");

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            ItemDAO.deleteItem(item.getName());
            approvedItems = new FilteredList<>(ItemDAO.getAllItems(), i -> i.isApproved() && !i.getName().isEmpty() && !i.getFoundBy().isEmpty());
            sortedApprovedItems = new SortedList<>(approvedItems);
            approvedTable.setItems(sortedApprovedItems);
            applyFilters(searchField.getText().toLowerCase());
            showInfoDialog("Success", "Item removed from system: " + item.getName());
        }
    }

    private void viewItemDetails(Item item) {
        if (item.getFileUrl() != null && !item.getFileUrl().isEmpty()) {
            File file = new File(item.getFileUrl());
            if (file.exists() && file.isFile()) {
                Image image = new Image(file.toURI().toString(), 600, 400, true, true);
                ImageView imageView = new ImageView(image);
                imageView.setPreserveRatio(true);
                imageView.setFitWidth(600);
                imageView.setFitHeight(400);

                Label infoLabel = new Label("Name: " + item.getName() + "\nFound By: " + item.getFoundBy() + "\nDate Found: " + item.getDate());
                infoLabel.setWrapText(true);
                infoLabel.setStyle("-fx-text-fill: #1A4A6B; -fx-font-size: 14px;");

                VBox content = new VBox(10, infoLabel, imageView);
                content.setStyle("-fx-padding: 15; -fx-background-color: #F5EFE6;");

                Stage stage = new Stage();
                stage.setTitle("Attachment for " + item.getName());
                stage.setScene(new Scene(content));
                stage.show();
                return;
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Item Details");
        alert.setHeaderText("Details for: " + item.getName());
        alert.setContentText("Found By: " + item.getFoundBy() + "\nDate Found: " + item.getDate() + "\nNo attachments available.");
        alert.showAndWait();
    }

    private void showInfoDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}