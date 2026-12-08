package org.meridianoutpost.repository;

import com.mysql.cj.protocol.a.SqlDateValueEncoder;
import org.meridianoutpost.dal.DatabaseConnection;
import org.meridianoutpost.model.EnergyCellsItem;
import org.meridianoutpost.model.HandType;
import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.model.ItemType;
import org.meridianoutpost.model.MedicalItem;
import org.meridianoutpost.model.ProtectiveEquipmentItem;
import org.meridianoutpost.model.SpecialTechItem;
import org.meridianoutpost.model.TechnologyTier;
import org.meridianoutpost.model.ToolItem;
import org.meridianoutpost.model.WeaponItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryRepository {

    public String readItemsHandType(int itemId) throws SQLException {
        String sql = "SELECT hand_type FROM items WHERE item_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("hand_type");
            }
        }
        return null;
    }

    public void equipItem(int inventoryId, int slotNumber, int requiredHandType) throws SQLException {
        String sql = "UPDATE item_in_inventory SET is_equipped = ? WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, requiredHandType);
            statement.setInt(2, inventoryId);
            statement.setInt(3, slotNumber);
            statement.executeUpdate();
        }
    }

    public String readItemName(int itemId) throws SQLException {
        String sql = "SELECT name FROM items WHERE item_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("name");
            }
        }
        return null;
    }

    public List<Integer> checkIsEquipped(int inventoryId) throws SQLException {
        List<Integer> equipped = new ArrayList<>();
        String sql = "SELECT is_equipped FROM item_in_inventory WHERE inventory_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                equipped.add(resultSet.getInt("is_equipped"));
            }
        }
        return equipped;
    }

    public int readItemId(int inventoryId, int slotNumber) throws SQLException {
        String sql = "SELECT item_id FROM item_in_inventory WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            statement.setInt(2, slotNumber);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("item_id");
            }
        }
        return -1;
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber) throws SQLException {
        String sql = "DELETE FROM item_in_inventory WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            statement.setInt(2, slotNumber);
            statement.executeUpdate();
        }
    }

    public void remoteItemFromInventory(int inventoryId, int slotNumber, int removeAmount) throws SQLException {
        String sql = "UPDATE item_in_inventory SET quantity = quantity - ? WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, removeAmount);
            statement.setInt(2, inventoryId);
            statement.setInt(3, slotNumber);
            statement.executeUpdate();
        }
    }

    public int getQuantityFromSlot(int inventoryId, int slotNumber) throws SQLException {
        String sql = "SELECT quantity FROM item_in_inventory WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            statement.setInt(2, slotNumber);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("quantity");
            }
        }
        return 0;
    }

    public void addAvailableSlots(int inventoryId, int additionalSlots) throws SQLException {
        String sql = "UPDATE inventory SET unlocked_slots = unlocked_slots + ? WHERE inventory_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, additionalSlots);
            statement.setInt(2, inventoryId);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Inventory not found with ID: " + inventoryId);
            }
        }
    }

    public int getUnlockedSlots(int inventoryId) throws SQLException {
        String sql = "SELECT unlocked_slots FROM inventory WHERE inventory_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("unlocked_slots");
                }
            }
        }
        throw new SQLException("Inventory not found with ID: " + inventoryId);
    }

    public double getInventoryWeight(int inventoryId) throws SQLException {
        String sql = "SELECT SUM(i.weight * ii.quantity) AS total_weight " +
                     "FROM item_in_inventory ii " +
                     "JOIN items i ON ii.item_id = i.item_id " +
                     "WHERE ii.inventory_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_weight");
                }
            }
        }
        return 0; // Return 0 if no items are found
    }

    public void addItemToInventory(int inventoryId, Item item, int quantity, int slotNumber) throws SQLException {

        String sql = "INSERT INTO item_in_inventory (inventory_id, item_id, quantity, slot_number) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            statement.setInt(2, item.getId());
            statement.setInt(3, quantity);
            statement.setInt(4, slotNumber);
            statement.executeUpdate();
        }
    }

    public List<Integer> getUsedSlotNumbers(int inventoryId) throws SQLException {
        List<Integer> usedSlots = new ArrayList<>();
        String sql = "SELECT slot_number FROM item_in_inventory WHERE inventory_id = ? AND slot_number IS NOT NULL ORDER BY slot_number ASC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    usedSlots.add(rs.getInt("slot_number"));
                }
            }
        }
        return usedSlots;
    }

    public int getItemStackSize(int id) throws SQLException {
        String sql = "SELECT max_stackable FROM items WHERE item_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("max_stackable");
                }
            }
        }
        throw new SQLException("Item not found with ID: " + id);
    }

    public Item getItemById(int id) throws SQLException {
        for (Item item : getAllItems()) {
            if (item.getId() != null && item.getId() == id) {
                return item;
            }
        }
        throw new SQLException("Item not found with ID: " + id);
    }

    public List<InventorySlot> getInventory(int inventoryId) throws SQLException {
        List<InventorySlot> items = new ArrayList<>();
        String sql = "SELECT * FROM item_in_inventory WHERE inventory_id = ? ORDER BY slot_number ASC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int inventory_id = rs.getInt("inventory_id");
                    int item_id = rs.getInt("item_id");
                    int quantity = rs.getInt("quantity");
                    int slot_number = rs.getInt("slot_number");
                    int is_equipped_number = rs.getInt("is_equipped");
                    boolean is_equipped;
                    if (is_equipped_number != 0) {
                        is_equipped = true;
                    } else {
                        is_equipped = false;
                    }
                    Item item = getItemById(item_id);
                    InventorySlot slot = new InventorySlot(id, inventory_id, item, quantity, slot_number, is_equipped);
                    items.add(slot);
                }
            }
        }
        return items;
    }



    public List<Item> getAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                switch (rs.getString("item_type")) {
                    case "MEDICALSUPPLIES" -> {
                        int id = rs.getInt("item_id");
                        String name = rs.getString("name");
                        String description = rs.getString("description");
                        double value = rs.getDouble("value");
                        double weight = rs.getDouble("weight");
                        ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                        Integer healthGain = rs.getInt("health_gain");
                        Integer energyGain = rs.getInt("energy_gain");
                        Double damageReduction = rs.getDouble("damage_reduction");
                        MedicalItem medicalItem = new MedicalItem(id, name, description, value, weight, itemType, healthGain, energyGain, damageReduction);
                        items.add(medicalItem);
                    }
                    case "PROTECTIVEEQUIPMENT" -> {
                        int id = rs.getInt("item_id");
                        String name = rs.getString("name");
                        String description = rs.getString("description");
                        double value = rs.getDouble("value");
                        double weight = rs.getDouble("weight");
                        ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                        Integer defense = rs.getInt("defense");
                        Integer heatResistance = rs.getInt("heat_resistance");
                        Integer coldResistance = rs.getInt("cold_resistance");
                        Double oxygenTankCapacity = rs.getDouble("oxygen_tank_capacity");
                        TechnologyTier technologyTier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                        ProtectiveEquipmentItem protectiveEquipmentItem = new ProtectiveEquipmentItem(id, name, description, value, weight, itemType, defense, heatResistance, coldResistance, oxygenTankCapacity, technologyTier);
                        items.add(protectiveEquipmentItem);
                    }
                    case "ENERGYCELLS" -> {
                        int id = rs.getInt("item_id");
                        String name = rs.getString("name");
                        String description = rs.getString("description");
                        double value = rs.getDouble("value");
                        double weight = rs.getDouble("weight");
                        ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                        Double energyCapacity = rs.getDouble("energy_capacity");
                        String energyCellType = rs.getString("energy_cell_type");
                        EnergyCellsItem energyCellsItem = new EnergyCellsItem(id, name, description, value, weight, itemType, energyCapacity, energyCellType);
                        items.add(energyCellsItem);
                    }
                    case "TOOL" -> {
                        int id = rs.getInt("item_id");
                        String name = rs.getString("name");
                        String description = rs.getString("description");
                        double value = rs.getDouble("value");
                        double weight = rs.getDouble("weight");
                        ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                        Integer durability = rs.getInt("durability");
                        HandType handType = HandType.valueOf(rs.getString("hand_type"));
                        TechnologyTier technologyTier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                        ToolItem toolItem = new ToolItem(id, name, description, value, weight, itemType, durability, handType, technologyTier);
                        items.add(toolItem);
                    }
                    case "SPECIALTECHITEM" -> {
                        int id = rs.getInt("item_id");
                        String name = rs.getString("name");
                        String description = rs.getString("description");
                        double value = rs.getDouble("value");
                        double weight = rs.getDouble("weight");
                        ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                        TechnologyTier technologyTier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                        Integer researchPointsRequired = rs.getInt("research_points_required");
                        SpecialTechItem specialTechItem = new SpecialTechItem(id, name, description, value, weight, itemType, technologyTier, researchPointsRequired);
                        items.add(specialTechItem);
                    }
                    case "WEAPON" -> {
                        int id = rs.getInt("item_id");
                        String name = rs.getString("name");
                        String description = rs.getString("description");
                        double value = rs.getDouble("value");
                        double weight = rs.getDouble("weight");
                        ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                        HandType handType = HandType.valueOf(rs.getString("hand_type"));
                        Integer damage = rs.getInt("damage");
                        Integer energyCellsCapacity = rs.getInt("energy_cells_capacity");
                        WeaponItem weaponItem = new WeaponItem(id, name, description, value, weight, itemType, handType, damage, energyCellsCapacity);
                        items.add(weaponItem);
                    }
                }

            }
        }
        return items;
    }
}
