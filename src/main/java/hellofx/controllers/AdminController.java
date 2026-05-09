package hellofx.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.awt.Desktop;
import java.io.File;

import hellofx.Item;
import hellofx.ItemDAO;
import hellofx.NotificationManager;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

public class AdminController {

    @FXML private TableView<Item> pendingTable;
    @FXML private TableColumn<Item, String> itemNameColumn;
    @FXML private TableColumn<Item, String> descriptionColumn;
    @FXML private TableColumn<Item, String> foundByColumn;
    @FXML private TableColumn<Item, String> dateFoundColumn;
    @FXML private TableColumn<Item, String> attachmentColumn;
    @FXML private TableColumn<Item, Void> actionColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;

    private SortedList<Item> sortedPendingItems;
    private FilteredList<Item> pendingItems;
    private boolean sortNameAsc = true;
    private boolean sortFoundByAsc = true;
    private boolean sortDateAsc = true;

    @FXML
    public void initialize() {
        System.out.println("AdminController: Initializing...");
        try {
            itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
            descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
            foundByColumn.setCellValueFactory(new PropertyValueFactory<>("foundBy"));
            dateFoundColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

            // Add action column with admin buttons
            addActionColumn();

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

            pendingItems = new FilteredList<>(ItemDAO.getAllItems(), item -> !item.isApproved() && !item.getName().isEmpty() && !item.getDescription().isEmpty() && !item.getFoundBy().isEmpty());
            sortedPendingItems = new SortedList<>(pendingItems);
            pendingTable.setItems(sortedPendingItems);
            pendingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            
            addAttachmentColumn();
            addActionColumn();
            
            // Setup filter options
            filterCombo.setItems(FXCollections.observableArrayList(
                "Item Name", "Date Found", "Found By", "Has Attachment", "No Attachment"
            ));
            filterCombo.setValue("Item Name");
            filterCombo.setOnAction(event -> applyFilters(searchField.getText().toLowerCase()));
            
            System.out.println("AdminController: Loaded " + pendingItems.size() + " pending items");
        } catch (Exception e) {
            System.err.println("AdminController: Error initializing: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Database Error", "Failed to load pending items from database: " + e.getMessage());
        }
    }

    private void addActionColumn() {
        actionColumn.setCellFactory(new Callback<TableColumn<Item, Void>, javafx.scene.control.TableCell<Item, Void>>() {
            @Override
            public javafx.scene.control.TableCell<Item, Void> call(TableColumn<Item, Void> param) {
                return new javafx.scene.control.TableCell<Item, Void>() {
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            final Item tableItem = getTableView().getItems().get(getIndex());
                            
                            // Create approve button
                            Button approveBtn = new Button("Approve");
                            approveBtn.setStyle("-fx-background-color: #70AD47; -fx-text-fill: white; -fx-padding: 4 8 4 8; -fx-font-size: 10px; -fx-cursor: hand;");
                            approveBtn.setOnAction(event -> approveClaim(tableItem));
                            
                            // Add button to HBox
                            javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                            hbox.setStyle("-fx-alignment: CENTER;");
                            hbox.getChildren().addAll(approveBtn);
                            
                            setGraphic(hbox);
                        }
                    }
                };
            }
        });
    }

    private void addAttachmentColumn() {
        attachmentColumn.setCellFactory(new Callback<TableColumn<Item, String>, javafx.scene.control.TableCell<Item, String>>() {
            @Override
            public javafx.scene.control.TableCell<Item, String> call(TableColumn<Item, String> param) {
                return new javafx.scene.control.TableCell<Item, String>() {
                    private final Button viewBtn = new Button("View");
                    private final Label noAttachmentLabel = new Label("No Attachments");

                    {
                        viewBtn.setStyle("-fx-background-color: #1A4A6B; -fx-text-fill: #000000; -fx-font-weight: normal; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
                        viewBtn.setOnAction(event -> {
                            Item item = getTableView().getItems().get(getIndex());
                            if (item.getFileUrl() != null && !item.getFileUrl().isEmpty()) {
                                showAttachment(item);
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
                            Item tableItem = getTableView().getItems().get(getIndex());
                            if (tableItem.getFileUrl() != null && !tableItem.getFileUrl().isEmpty()) {
                                setGraphic(viewBtn);
                            } else {
                                setGraphic(noAttachmentLabel);
                            }
                        }
                    }
                };
            }
        });
    }

    private void approveClaim(Item item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Approve Request");
        alert.setHeaderText("Approve request for: " + item.getName() + "?");
        alert.setContentText("This will approve the pending item.");
        
        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            ItemDAO.approveItem(item.getName());
            item.approve();
            NotificationManager.showNotification("Item approved: " + item.getName());
            
            // Refresh the filtered list
            @SuppressWarnings("unchecked")
            FilteredList<Item> filteredList = (FilteredList<Item>) sortedPendingItems.getSource();
            filteredList.setPredicate(null);
            filteredList.setPredicate(itemToFilter -> !itemToFilter.isApproved());
            
            System.out.println("Claim approved for item: " + item.getName());
        }
    }

    private void showAttachment(Item item) {
        String fileUrl = item.getFileUrl();
        if (fileUrl != null && !fileUrl.isEmpty()) {
            try {
                File file = new File(fileUrl);
                if (file.exists()) {
                    Desktop.getDesktop().open(file);
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("File Not Found");
                    alert.setHeaderText(null);
                    alert.setContentText("The attachment file no longer exists at: " + fileUrl);
                    alert.showAndWait();
                }
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Opening Attachment");
                alert.setHeaderText(null);
                alert.setContentText("Could not open attachment: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }

    private void showInfoDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
        
        if ("Item Name".equals(filterValue)) {
            sortedPendingItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        } else if ("Found By".equals(filterValue)) {
            sortedPendingItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
        } else if ("Date Found".equals(filterValue)) {
            sortedPendingItems.setComparator((item1, item2) -> {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate d1 = LocalDate.parse(item1.getDate(), formatter);
                    LocalDate d2 = LocalDate.parse(item2.getDate(), formatter);
                    return d1.compareTo(d2);
                } catch (DateTimeParseException e) {
                    return item1.getDate().compareTo(item2.getDate());
                }
            });
        }

        pendingItems.setPredicate(item -> {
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

            return !item.isApproved() && matchesSearch && matchesFilter;
        });
    }

    @FXML
    public void approveSelectedItem() {
        Item selected = pendingTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            ItemDAO.approveItem(selected.getName());
            selected.approve();

            NotificationManager.showNotification("Item approved: " + selected.getName());

            // Refresh the filtered list to hide the approved item
            @SuppressWarnings("unchecked")
            FilteredList<Item> filteredList = (FilteredList<Item>) sortedPendingItems.getSource();
            filteredList.setPredicate(null);
            filteredList.setPredicate(item -> !item.isApproved());
        }
    }

    @FXML
    public void handleGoBack() {
        HomeController.getInstance().goHome();
    }

    @FXML
    public void goHome() {
        HomeController.getInstance().goHome();
    }

    @FXML
    public void showAccountChoice() {
        HomeController.getInstance().showAccountChoice();
    }

    @FXML
    public void goToNotifications() {
        HomeController.openNotifications();
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}