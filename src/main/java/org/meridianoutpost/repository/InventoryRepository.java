package org.meridianoutpost.repository;

import org.meridianoutpost.dal.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InventoryRepository {
    public void addItem(String name, String description, Double value, Double weight, String itemType) throws SQLException {
        String sql = "INSERT INTO items (name, description, value, weight, item_type) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, description);
            statement.setDouble(3, value);
            statement.setDouble(4, weight);
            statement.setString(5, itemType);
            statement.executeUpdate();
        }
    }
}
