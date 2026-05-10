package hellofx.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import hellofx.App;
import hellofx.Item;
import hellofx.ItemDAO;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminRetrieveController {

    @FXML private TableView<Item> retrieveTable;
    @FXML private TableColumn<Item, String> itemNameColumn;
    @FXML private TableColumn<Item, String> foundByColumn;
    @FXML private TableColumn<Item, String> dateFoundColumn;
    @FXML private TableColumn<Item, String> descriptionColumn;
    @FXML private TableColumn<Item, Void> actionColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;

    private SortedList<Item> sortedRetrieveItems;
    private FilteredList<Item> retrieveItems;
    private boolean sortNameAsc = true;
    private boolean sortFoundByAsc = true;
    private boolean sortDateAsc = true;

    @FXML
    public void initialize() {
        System.out.println("AdminRetrieveController: Initializing...");
        try {
            itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
            foundByColumn.setCellValueFactory(new PropertyValueFactory<>("foundBy"));
            dateFoundColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
            descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

            addActionColumn();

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

            retrieveItems = new FilteredList<>(ItemDAO.getAllItems(), item -> item.isApproved() && !item.getName().isEmpty() && !item.getDescription().isEmpty() && !item.getFoundBy().isEmpty() && "pending_claim".equals(item.getStatus()));
            sortedRetrieveItems = new SortedList<>(retrieveItems);
            retrieveTable.setItems(sortedRetrieveItems);
            retrieveTable.setColumnResizePolicy(javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY);
            
            filterCombo.setItems(FXCollections.observableArrayList(
                "Item Name", "Date Found", "Found By", "Has Attachment", "No Attachment"
            ));
            filterCombo.setValue("Item Name");
            filterCombo.setOnAction(event -> applyFilters(searchField.getText().toLowerCase()));
            
            System.out.println("AdminRetrieveController: Loaded " + retrieveItems.size() + " approved items");
        } catch (Exception e) {
            System.err.println("AdminRetrieveController: Error initializing: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to load approved items from database: " + e.getMessage());
        }
    }

    private void addActionColumn() {
        actionColumn.setCellFactory(param -> new javafx.scene.control.TableCell<Item, Void>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Item tableItem = getTableView().getItems().get(getIndex());
                    Button approveBtn = new Button("Approve Claim Request");
                    approveBtn.setStyle("-fx-background-color: #1B4F72; -fx-text-fill: #E8A020; -fx-padding: 6 10 6 10; -fx-font-size: 12px; -fx-cursor: hand;");
                    approveBtn.setOnAction(event -> approveClaim(tableItem));
                    Button rejectBtn = new Button("Remove Request");
                    rejectBtn.setStyle("-fx-background-color: #C0504D; -fx-text-fill: white; -fx-padding: 6 10 6 10; -fx-font-size: 12px; -fx-cursor: hand;");
                    rejectBtn.setOnAction(event -> rejectClaim(tableItem));
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                    hbox.setStyle("-fx-alignment: CENTER;");
                    hbox.getChildren().addAll(approveBtn, rejectBtn);
                    setGraphic(hbox);
                }
            }
        });
    }

    private void approveClaim(Item item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Approve Claim Request");
        alert.setHeaderText("Approve claim request for: " + item.getName() + "?");
        alert.setContentText("This will remove the item from the system as claimed.");
        
        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            ItemDAO.deleteItem(item.getName());
            retrieveItems = new FilteredList<>(ItemDAO.getAllItems(), i -> i.isApproved() && !i.getName().isEmpty() && !i.getDescription().isEmpty() && !i.getFoundBy().isEmpty() && "pending_claim".equals(i.getStatus()));
            sortedRetrieveItems = new SortedList<>(retrieveItems);
            retrieveTable.setItems(sortedRetrieveItems);
            System.out.println("Claim approved and item removed from system: " + item.getName());
            showInfoDialog("Success", "Claim approved and item removed from system: " + item.getName());
        }
    }

    private void rejectClaim(Item item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Remove Claim Request");
        alert.setHeaderText("Remove claim request for: " + item.getName() + "?");
        alert.setContentText("This will reject the claim request and make the item available again.");
        
        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            ItemDAO.updateStatus(item.getName(), "available");
            retrieveItems = new FilteredList<>(ItemDAO.getAllItems(), i -> i.isApproved() && !i.getName().isEmpty() && !i.getDescription().isEmpty() && !i.getFoundBy().isEmpty() && "pending_claim".equals(i.getStatus()));
            sortedRetrieveItems = new SortedList<>(retrieveItems);
            retrieveTable.setItems(sortedRetrieveItems);
            System.out.println("Claim request removed for item: " + item.getName());
            showInfoDialog("Success", "Claim request removed for: " + item.getName());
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

    @FXML
    public void sortByName() {
        if (sortNameAsc) {
            sortedRetrieveItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        } else {
            sortedRetrieveItems.setComparator((item1, item2) -> item2.getName().compareToIgnoreCase(item1.getName()));
        }
        sortNameAsc = !sortNameAsc;
    }

    @FXML
    public void sortByFoundBy() {
        if (sortFoundByAsc) {
            sortedRetrieveItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
        } else {
            sortedRetrieveItems.setComparator((item1, item2) -> item2.getFoundBy().compareToIgnoreCase(item1.getFoundBy()));
        }
        sortFoundByAsc = !sortFoundByAsc;
    }

    @FXML
    public void sortByDate() {
        if (sortDateAsc) {
            sortedRetrieveItems.setComparator((item1, item2) -> {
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
            sortedRetrieveItems.setComparator((item1, item2) -> {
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
    }

    private void applyFilters(String searchText) {
        final String filterValue = filterCombo.getValue() == null ? "Item Name" : filterCombo.getValue();
        
        switch (filterValue) {
            case "Found By" -> sortedRetrieveItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
            case "Date Found" -> sortedRetrieveItems.setComparator((item1, item2) -> {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate d1 = LocalDate.parse(item1.getDate(), formatter);
                    LocalDate d2 = LocalDate.parse(item2.getDate(), formatter);
                    return d1.compareTo(d2);
                } catch (DateTimeParseException e) {
                    return item1.getDate().compareTo(item2.getDate());
                }
            });
            default -> sortedRetrieveItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        }

        retrieveItems.setPredicate(item -> {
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

            return item.isApproved() && "pending_claim".equals(item.getStatus()) && matchesSearch && matchesFilter;
        });
    }

    @FXML
    public void handleGoBack() {
        try {
            App.loadScene("adminHome.fxml");
        } catch (Exception e) {
            System.err.println("AdminRetrieveController: Failed to load adminHome.fxml: " + e.getMessage());
        }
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