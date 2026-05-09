package hellofx.controllers;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import hellofx.Item;
import hellofx.ItemDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class RetrievalController {

    @FXML private TableView<Item> claimTable;
    @FXML private TableColumn<Item,String> itemNameColumn;
    @FXML private TableColumn<Item,String> foundByColumn;
    @FXML private TableColumn<Item,String> dateFoundColumn;
    @FXML private TableColumn<Item,String> attachmentColumn;
    @FXML private TableColumn<Item, Void> actionColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
    
    private SortedList<Item> sortedClaimItems;
    private FilteredList<Item> claimItems;
    private boolean sortNameAsc = true;
    private boolean sortFoundByAsc = true;
    private boolean sortDateAsc = true;

    @FXML
    public void handleGoBack(ActionEvent event) {
        HomeController.getInstance().goHome();
    }

    @FXML
    public void goHome(ActionEvent event) {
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

    @FXML
    public void initialize() {
        System.out.println("RetrievalController: Initializing...");
        try {
            itemNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
            foundByColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFoundBy()));
            dateFoundColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));
            attachmentColumn.setCellFactory(col -> new TableCell<Item, String>() {
                private final Button openBtn = new Button("View");
                private final Label noAttachmentLabel = new Label("No Attachments");

                {
                    openBtn.setStyle("-fx-background-color: #1A4A6B; -fx-text-fill: #000000; -fx-font-weight: normal; -fx-padding: 5 12 5 12; -fx-cursor: hand;");
                    noAttachmentLabel.setStyle("-fx-text-fill: #000000; -fx-font-weight: normal;");
                    openBtn.setOnAction(event -> {
                        Item item = getTableView().getItems().get(getIndex());
                        openAttachment(item);
                    });
                }

                @Override
                protected void updateItem(String fileUrl, boolean empty) {
                    super.updateItem(fileUrl, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        Item current = getTableView().getItems().get(getIndex());
                        if (current.getFileUrl() != null && !current.getFileUrl().isEmpty()) {
                            setGraphic(openBtn);
                        } else {
                            setGraphic(noAttachmentLabel);
                        }
                    }
                }
            });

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

            claimItems = new FilteredList<>(ItemDAO.getAllItems(), item -> item.isApproved() && !item.getName().isEmpty() && !item.getFoundBy().isEmpty() && "available".equals(item.getStatus()));
            sortedClaimItems = new SortedList<>(claimItems);
            claimTable.setItems(sortedClaimItems);
            claimTable.setColumnResizePolicy(javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY);
            
            filterCombo.setItems(FXCollections.observableArrayList(
                "Item Name", "Date Found", "Found By", "Has Attachment", "No Attachment"
            ));
            filterCombo.setValue("Item Name");
            filterCombo.setOnAction(event -> applyFilters(searchField.getText().toLowerCase()));
            filterCombo.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters(searchField.getText().toLowerCase()));
            searchField.textProperty().addListener((obs, oldText, newText) -> applyFilters(newText.toLowerCase()));
            searchField.setOnAction(event -> applyFilters(searchField.getText().toLowerCase()));
            
            System.out.println("RetrievalController: Loaded " + claimItems.size() + " approved items");
        } catch (Exception e) {
            System.err.println("RetrievalController: Error initializing: " + e.getMessage());
            showErrorDialog("Database Error", "Failed to load approved items from database: " + e.getMessage());
        }
    }

    private void addActionColumn() {
        actionColumn.setCellFactory(param -> new javafx.scene.control.TableCell<Item, Void>() {
            private final Button claimBtn = new Button("Request to be Claimed");

            {
                claimBtn.setStyle("-fx-background-color: #1A4A6B; -fx-text-fill: #E8A838; -fx-padding: 5 15 5 15; -fx-cursor: hand;");
                claimBtn.setOnAction(event -> {
                    Item item = getTableView().getItems().get(getIndex());
                    requestClaim(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(claimBtn);
                }
            }
        });
    }

    private void openAttachment(Item item) {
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
            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Could not open attachment: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }

    private void requestClaim(Item item) {
        ItemDAO.updateStatus(item.getName(), "pending_claim");
        claimItems = new FilteredList<>(ItemDAO.getAllItems(), i -> i.isApproved() && !i.getName().isEmpty() && !i.getFoundBy().isEmpty() && "available".equals(i.getStatus()));
        sortedClaimItems = new SortedList<>(claimItems);
        claimTable.setItems(sortedClaimItems);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Claim Request Submitted");
        alert.setHeaderText("Claim request submitted for: " + item.getName());
        alert.setContentText("Your claim request has been submitted and will be reviewed by an administrator.");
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
            sortedClaimItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        } else {
            sortedClaimItems.setComparator((item1, item2) -> item2.getName().compareToIgnoreCase(item1.getName()));
        }
        sortNameAsc = !sortNameAsc;
    }

    @FXML
    public void sortByFoundBy() {
        if (sortFoundByAsc) {
            sortedClaimItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
        } else {
            sortedClaimItems.setComparator((item1, item2) -> item2.getFoundBy().compareToIgnoreCase(item1.getFoundBy()));
        }
        sortFoundByAsc = !sortFoundByAsc;
    }

    @FXML
    public void sortByDate() {
        if (sortDateAsc) {
            sortedClaimItems.setComparator((item1, item2) -> {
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
            sortedClaimItems.setComparator((item1, item2) -> {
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
        final String normalizedSearch = searchText == null ? "" : searchText.trim().toLowerCase();
        final String filterValue = filterCombo.getValue() == null ? "Item Name" : filterCombo.getValue();

        switch (filterValue) {
            case "Found By" -> sortedClaimItems.setComparator((item1, item2) -> item1.getFoundBy().compareToIgnoreCase(item2.getFoundBy()));
            case "Date Found" -> sortedClaimItems.setComparator((item1, item2) -> {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate d1 = LocalDate.parse(item1.getDate(), formatter);
                    LocalDate d2 = LocalDate.parse(item2.getDate(), formatter);
                    return d1.compareTo(d2);
                } catch (DateTimeParseException e) {
                    return item1.getDate().compareTo(item2.getDate());
                }
            });
            default -> sortedClaimItems.setComparator((item1, item2) -> item1.getName().compareToIgnoreCase(item2.getName()));
        }

        claimItems.setPredicate(item -> {
            boolean matchesSearch = normalizedSearch.isEmpty();
            if (!normalizedSearch.isEmpty()) {
                matchesSearch = switch (filterValue) {
                    case "Item Name" -> item.getName().toLowerCase().contains(normalizedSearch);
                    case "Found By" -> item.getFoundBy().toLowerCase().contains(normalizedSearch);
                    case "Date Found" -> item.getDate().toLowerCase().contains(normalizedSearch);
                    default -> item.getName().toLowerCase().contains(normalizedSearch) ||
                               item.getFoundBy().toLowerCase().contains(normalizedSearch) ||
                               item.getDate().toLowerCase().contains(normalizedSearch);
                };
            }

            boolean matchesFilter = true;
            if ("Has Attachment".equals(filterValue)) {
                matchesFilter = item.getFileUrl() != null && !item.getFileUrl().isEmpty();
            } else if ("No Attachment".equals(filterValue)) {
                matchesFilter = item.getFileUrl() == null || item.getFileUrl().isEmpty();
            }

            return item.isApproved() && "available".equals(item.getStatus()) && matchesSearch && matchesFilter;
        });
    }

    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}