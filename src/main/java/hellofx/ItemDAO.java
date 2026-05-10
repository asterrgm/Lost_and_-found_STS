package hellofx;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ItemDAO {

    public static ObservableList<Item> getAllItems() {
        ObservableList<Item> list = FXCollections.observableArrayList();
        System.out.println("ItemDAO: Attempting to get all items from database...");

        String sql = "SELECT * FROM items";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("ItemDAO: Database connection successful, executing query...");
            int count = 0;
            while (rs.next()) {
                String status = "available";
                try {
                    status = rs.getString("status");
                } catch (SQLException e) {
                    // status column may not exist, use default
                }
                Item item = new Item(
                        rs.getString("name"),
                        rs.getString("found_by"),
                        rs.getString("date_found"),
                        rs.getString("description"),
                        rs.getString("file_url"),
                        status
                );
                if(rs.getBoolean("approved")) item.approve();
                list.add(item);
                count++;
                System.out.println("ItemDAO: Loaded item: " + item.getName() + " (approved: " + item.isApproved() + ", status: " + item.getStatus() + ")");
            }
            System.out.println("ItemDAO: Total items loaded: " + count);

        } catch (SQLException e) {
            System.err.println("ItemDAO: Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("ItemDAO: Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }

        return list;
    }

    public static void addItem(Item item) {
        try {
            String sql = "INSERT INTO items (name, found_by, date_found, description, approved, file_url, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, item.getName());
                stmt.setString(2, item.getFoundBy());
                stmt.setString(3, item.getDate());
                stmt.setString(4, item.getDescription());
                stmt.setBoolean(5, item.isApproved());
                stmt.setString(6, item.getFileUrl());
                stmt.setString(7, item.getStatus());

                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            // If status column doesn't exist, try without it
            String sql = "INSERT INTO items (name, found_by, date_found, description, approved, file_url) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, item.getName());
                stmt.setString(2, item.getFoundBy());
                stmt.setString(3, item.getDate());
                stmt.setString(4, item.getDescription());
                stmt.setBoolean(5, item.isApproved());
                stmt.setString(6, item.getFileUrl());

                stmt.executeUpdate();
            } catch (SQLException ex) {
                e.printStackTrace();
            }
        }
    }

    public static void approveItem(String name) {
        String sql = "UPDATE items SET approved = TRUE WHERE name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void rejectItem(String name) {
        deleteItem(name);
    }

    public static void deleteItem(String name) {
        String sql = "DELETE FROM items WHERE name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateStatus(String name, String status) {
        String sql = "UPDATE items SET status = ? WHERE name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setString(2, name);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}