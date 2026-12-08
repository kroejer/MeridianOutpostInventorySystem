package org.meridianoutpost.repository;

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

    public List<InventorySlot> getInventorySlots(int inventoryId) throws SQLException {
        Map<Integer, Item> itemsById = new HashMap<>();
        for (Item item : getAllItems()) {
            itemsById.put(item.getId(), item);
        }

        List<InventorySlot> slots = new ArrayList<>();
        String sql = "SELECT id, inventory_id, item_id, quantity, slot_number, is_equipped " +
                "FROM item_in_inventory WHERE inventory_id = ? ORDER BY slot_number ASC, id ASC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int invId = rs.getInt("inventory_id");
                    int itemId = rs.getInt("item_id");
                    int quantity = rs.getInt("quantity");
                    Integer slotNumber = rs.getObject("slot_number", Integer.class);
                    boolean equipped = rs.getBoolean("is_equipped");

                    Item item = itemsById.get(itemId);
                    if (item != null) {
                        slots.add(new InventorySlot(id, invId, item, quantity, slotNumber, equipped));
                    }
                }
            }
        }
        return slots;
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
