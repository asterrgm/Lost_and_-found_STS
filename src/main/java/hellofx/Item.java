package hellofx;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

public class Item {

    private final SimpleStringProperty name;
    private final SimpleStringProperty foundBy;
    private final SimpleStringProperty date;
    private final SimpleStringProperty description;
    private final SimpleBooleanProperty approved;
    private final SimpleStringProperty fileUrl;
    private final SimpleStringProperty status;

    public Item(String name, String foundBy, String date, String description) {
        this(name, foundBy, date, description, null);
    }

    public Item(String name, String foundBy, String date, String description, String fileUrl) {
        this(name, foundBy, date, description, fileUrl, "available");
    }

    public Item(String name, String foundBy, String date, String description, String fileUrl, String status) {
        this.name = new SimpleStringProperty(name);
        this.foundBy = new SimpleStringProperty(foundBy);
        this.date = new SimpleStringProperty(date);
        this.description = new SimpleStringProperty(description);
        this.approved = new SimpleBooleanProperty(false);
        this.fileUrl = new SimpleStringProperty(fileUrl);
        this.status = new SimpleStringProperty(status);
    }

    public String getName() { return name.get(); }
    public String getFoundBy() { return foundBy.get(); }
    public String getDate() { return date.get(); }
    public String getDescription() { return description.get(); }
    public boolean isApproved() { return approved.get(); }
    public void approve() { approved.set(true); }
    public String getFileUrl() { return fileUrl.get(); }
    public void setFileUrl(String url) { fileUrl.set(url); }
    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
}