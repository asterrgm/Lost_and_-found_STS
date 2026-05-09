package hellofx.controllers;

import hellofx.Item;
import hellofx.ItemDAO;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.awt.Desktop;
import java.io.File;

public class PendingController {

    @FXML private TableView<Item> pendingTable;
    @FXML private TableColumn<Item,String> itemNameColumn;
    @FXML private TableColumn<Item,String> foundByColumn;
    @FXML private TableColumn<Item,String> dateFoundColumn;
    @FXML private TableColumn<Item,String> descriptionColumn;
    @FXML private TableColumn<Item, Void> attachmentColumn;
    @FXML private TableColumn<Item, Void> retrievalColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    
    private SortedList<Item> sortedPendingItems;
    private FilteredList<Item> pendingItems;

    @FXML
    public void initialize() {
        System.out.println("PendingController: Initializing...");
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        foundByColumn.setCellValueFactory(new PropertyValueFactory<>("foundBy"));
        dateFoundColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Add attachment column with View button
        addAttachmentColumn();

        // Add retrieval column with Approve and Reject buttons
        addRetrievalColumn();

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
        pendingTable.setColumnResizePolicy(javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Setup filter options
        filterCombo.setItems(FXCollections.observableArrayList(
            "Item Name", "Date Found", "Found By", "Has Attachment", "No Attachment"
        ));
        filterCombo.setValue("Item Name");
        filterCombo.setOnAction(event -> applyFilters(searchField.getText().toLowerCase()));
        
        System.out.println("PendingController: Loaded " + pendingItems.size() + " pending items");
    }

    private void addAttachmentColumn() {
        attachmentColumn.setCellFactory(new Callback<TableColumn<Item, Void>, javafx.scene.control.TableCell<Item, Void>>() {
            @Override
            public javafx.scene.control.TableCell<Item, Void> call(TableColumn<Item, Void> param) {
                return new javafx.scene.control.TableCell<Item, Void>() {
                    private final Button viewBtn = new Button("View");

                    {
                        viewBtn.setStyle("-fx-background-color: #1a4d7a; -fx-text-fill: #000000; -fx-font-weight: normal; -fx-padding: 5 15 5 15; -fx-cursor: hand;");
                        viewBtn.setOnAction(event -> {
                            Item item = getTableView().getItems().get(getIndex());
                            viewAttachment(item);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            Item tableItem = getTableView().getItems().get(getIndex());
                            if (tableItem.getFileUrl() != null && !tableItem.getFileUrl().isEmpty()) {
                                setGraphic(viewBtn);
                            } else {
                                setGraphic(null);
                            }
                        }
                    }
                };
            }
        });
    }

    private void addRetrievalColumn() {
        retrievalColumn.setCellFactory(new Callback<TableColumn<Item, Void>, javafx.scene.control.TableCell<Item, Void>>() {
            @Override
            public javafx.scene.control.TableCell<Item, Void> call(TableColumn<Item, Void> param) {
                return new javafx.scene.control.TableCell<Item, Void>() {
                    private final Button approveBtn = new Button("Approve");
                    private final Button rejectBtn = new Button("Reject");

                    {
                        approveBtn.setStyle("-fx-background-color: green; -fx-text-fill: white; -fx-padding: 5 10 5 10; -fx-cursor: hand;");
                        rejectBtn.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-padding: 5 10 5 10; -fx-cursor: hand;");
                        approveBtn.setOnAction(event -> {
                            Item item = getTableView().getItems().get(getIndex());
                            approveItem(item);
                        });
                        rejectBtn.setOnAction(event -> {
                            Item item = getTableView().getItems().get(getIndex());
                            rejectItem(item);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                            hbox.getChildren().addAll(approveBtn, rejectBtn);
                            setGraphic(hbox);
                        }
                    }
                };
            }
        });
    }

    private void viewAttachment(Item item) {
        String fileUrl = item.getFileUrl();
        if (fileUrl != null && !fileUrl.isEmpty()) {
            try {
                File file = new File(fileUrl);
                if (file.exists()) {
                    Desktop.getDesktop().open(file);
                } else {
                    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                    alert.setTitle("File Not Found");
                    alert.setHeaderText(null);
                    alert.setContentText("The attachment file no longer exists at: " + fileUrl);
                    alert.showAndWait();
                }
            } catch (Exception e) {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Could not open attachment: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }

    private void approveItem(Item item) {
        ItemDAO.approveItem(item.getName());
        // Refresh the table
        pendingItems = new FilteredList<>(ItemDAO.getAllItems(), i -> !i.isApproved() && !i.getName().isEmpty() && !i.getDescription().isEmpty() && !i.getFoundBy().isEmpty());
        sortedPendingItems = new SortedList<>(pendingItems);
        pendingTable.setItems(sortedPendingItems);
        // Show confirmation
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Item Approved");
        alert.setHeaderText("Item approved: " + item.getName());
        alert.setContentText("The item has been approved and is now available for retrieval.");
        alert.showAndWait();
    }

    private void rejectItem(Item item) {
        ItemDAO.rejectItem(item.getName());
        // Refresh the table
        pendingItems = new FilteredList<>(ItemDAO.getAllItems(), i -> !i.isApproved() && !i.getName().isEmpty() && !i.getDescription().isEmpty() && !i.getFoundBy().isEmpty());
        sortedPendingItems = new SortedList<>(pendingItems);
        pendingTable.setItems(sortedPendingItems);
        // Show confirmation
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Item Rejected");
        alert.setHeaderText("Item rejected: " + item.getName());
        alert.setContentText("The item has been rejected and removed from the system.");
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
    public void sortByName() {
        System.out.println("PendingController: Sorting by name");
        sortedPendingItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        System.out.println("PendingController: Sort by name completed");
    }

    @FXML
    public void sortByFoundBy() {
        System.out.println("PendingController: Sorting by found by");
        sortedPendingItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
        System.out.println("PendingController: Sort by found by completed");
    }

    @FXML
    public void sortByDate() {
        System.out.println("PendingController: Sorting by date");
        sortedPendingItems.setComparator((item1, item2) -> {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate d1 = LocalDate.parse(item1.getDate(), formatter);
                LocalDate d2 = LocalDate.parse(item2.getDate(), formatter);
                return d2.compareTo(d1);
            } catch (DateTimeParseException e) {
                return item1.getDate().compareTo(item2.getDate());
            }
        });
        System.out.println("PendingController: Sort by date completed");
    }

    @FXML
    public void handleGoBack() {
        HomeController.getInstance().goHome();
    }
}