package org.meridianoutpost.repository;

import org.meridianoutpost.dal.DatabaseConnection;
import org.meridianoutpost.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InventoryRepository {

    public List<Item> loadAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items ORDER BY item_id ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                String itemTypeStr = rs.getString("item_type");
                if (itemTypeStr == null) {
                    continue;
                }
                int id = rs.getInt("item_id");
                String name = rs.getString("name");
                String description = rs.getString("description");
                double value = rs.getDouble("value");
                double weight = rs.getDouble("weight");
                int maxStackable = rs.getInt("max_stackable");

                switch (itemTypeStr) {
                    case "MEDICALSUPPLIES" -> {
                        Integer healthGain = rs.getInt("health_gain");
                        Integer energyGain = rs.getInt("energy_gain");
                        Double damageReduction = rs.getDouble("damage_reduction");
                        items.add(new MedicalItem(id, name, description, value, weight, ItemType.MEDICALSUPPLIES,
                                maxStackable, healthGain, energyGain, damageReduction));
                    }
                    case "PROTECTIVEEQUIPMENT" -> {
                        Integer defense = rs.getInt("defense");
                        Integer heatResistance = rs.getInt("heat_resistance");
                        Integer coldResistance = rs.getInt("cold_resistance");
                        Double oxygenTankCapacity = rs.getDouble("oxygen_tank_capacity");
                        TechnologyTier technologyTier = parseTechnologyTier(rs.getString("technology_tier"));
                        items.add(new ProtectiveEquipmentItem(id, name, description, value, weight, ItemType.PROTECTIVEEQUIPMENT,
                                maxStackable, defense, heatResistance, coldResistance, oxygenTankCapacity, technologyTier));
                    }
                    case "ENERGYCELLS" -> {
                        Double energyCapacity = rs.getDouble("energy_capacity");
                        String energyCellType = rs.getString("energy_cell_type");
                        items.add(new EnergyCellsItem(id, name, description, value, weight, ItemType.ENERGYCELLS,
                                maxStackable, energyCapacity, energyCellType));
                    }
                    case "TOOL" -> {
                        Integer durability = rs.getInt("durability");
                        HandType handType = parseHandType(rs.getString("hand_type"));
                        TechnologyTier technologyTier = parseTechnologyTier(rs.getString("technology_tier"));
                        items.add(new ToolItem(id, name, description, value, weight, ItemType.TOOL,
                                maxStackable, durability, handType, technologyTier));
                    }
                    case "SPECIALTECHITEM", "SPECIALTECHNOLOGY" -> {
                        TechnologyTier technologyTier = parseTechnologyTier(rs.getString("technology_tier"));
                        Integer researchPointsRequired = rs.getInt("research_points_required");
                        items.add(new SpecialTechItem(id, name, description, value, weight, ItemType.SPECIALTECHNOLOGY,
                                maxStackable, technologyTier, researchPointsRequired));
                    }
                    case "WEAPON" -> {
                        HandType handType = parseHandType(rs.getString("hand_type"));
                        TechnologyTier technologyTier = parseTechnologyTier(rs.getString("technology_tier"));
                        Integer damage = rs.getInt("damage");
                        Integer energyCellsCapacity = rs.getInt("energy_cells_capacity");
                        items.add(new WeaponItem(id, name, description, value, weight, ItemType.WEAPON,
                                maxStackable, handType, technologyTier, damage, energyCellsCapacity));
                    }
                }
            }
        }
        return items;
    }

    public Map<Integer, Inventory> loadAllInventories(Map<Integer, Item> itemsById) throws SQLException {
        Map<Integer, List<InventorySlot>> slotsByInventoryId = new HashMap<>();
        Map<Integer, Inventory> inventories = new LinkedHashMap<>();

        String slotsSql = "SELECT inventory_id, item_id, quantity, slot_number, is_equipped FROM item_in_inventory ORDER BY slot_number ASC";
        String inventorySql = "SELECT inventory_id, max_weight, unlocked_slots FROM inventory ORDER BY inventory_id ASC";

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(slotsSql);
                 ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int inventoryId = rs.getInt("inventory_id");
                    int itemId = rs.getInt("item_id");
                    int quantity = rs.getInt("quantity");
                    int slotNumber = rs.getInt("slot_number");
                    boolean isEquipped = rs.getInt("is_equipped") != 0;

                    Item item = itemsById.get(itemId);
                    if (item != null) {
                        slotsByInventoryId
                                .computeIfAbsent(inventoryId, ignored -> new ArrayList<>())
                                .add(new InventorySlot(item, quantity, slotNumber, isEquipped));
                    }
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(inventorySql);
                 ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int inventoryId = rs.getInt("inventory_id");
                    double maxWeight = rs.getDouble("max_weight");
                    int unlockedSlots = rs.getInt("unlocked_slots");
                    List<InventorySlot> slots = slotsByInventoryId.getOrDefault(inventoryId, new ArrayList<>());
                    inventories.put(inventoryId, new Inventory(inventoryId, maxWeight, unlockedSlots, slots));
                }
            }
        }

        return inventories;
    }

    public void insertInventorySlot(int inventoryId, InventorySlot slot) throws SQLException {
        inInventoryTransaction(inventoryId, connection -> {
            validateSlotCapacity(connection, inventoryId, slot);
            String checkSql = "SELECT 1 FROM item_in_inventory WHERE inventory_id = ? AND slot_number = ?";
            try (PreparedStatement statement = connection.prepareStatement(checkSql)) {
                statement.setInt(1, inventoryId);
                statement.setInt(2, slot.getSlotNumber());
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Slot " + slot.getSlotNumber() + " is already occupied.");
                    }
                }
            }

            String insertSql = "INSERT INTO item_in_inventory "
                    + "(inventory_id, item_id, quantity, slot_number, is_equipped) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                statement.setInt(1, inventoryId);
                statement.setInt(2, slot.getItem().getId());
                statement.setInt(3, slot.getQuantity());
                statement.setInt(4, slot.getSlotNumber());
                statement.setBoolean(5, slot.isEquipped());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Failed to add item to inventory.");
                }
            }
        });
    }

    private void validateSlotCapacity(Connection connection, int inventoryId, InventorySlot slot) throws SQLException {
        String inventorySql = "SELECT inventory.max_weight, inventory.unlocked_slots, "
                + "COUNT(item_in_inventory.id) AS used_slots, "
                + "COALESCE(SUM(items.weight * item_in_inventory.quantity), 0) AS current_weight "
                + "FROM inventory "
                + "LEFT JOIN item_in_inventory ON inventory.inventory_id = item_in_inventory.inventory_id "
                + "LEFT JOIN items ON item_in_inventory.item_id = items.item_id "
                + "WHERE inventory.inventory_id = ? GROUP BY inventory.inventory_id";
        double maxWeight;
        int unlockedSlots;
        int usedSlots;
        double currentWeight;
        try (PreparedStatement statement = connection.prepareStatement(inventorySql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Inventory not found with ID: " + inventoryId);
                }
                maxWeight = rs.getDouble("max_weight");
                unlockedSlots = rs.getInt("unlocked_slots");
                usedSlots = rs.getInt("used_slots");
                currentWeight = rs.getDouble("current_weight");
            }
        }

        String itemSql = "SELECT max_stackable, weight FROM items WHERE item_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(itemSql)) {
            statement.setInt(1, slot.getItem().getId());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Item not found with ID: " + slot.getItem().getId());
                }
                int maxStackable = rs.getInt("max_stackable");
                double itemWeight = rs.getDouble("weight");
                if (slot.getQuantity() > maxStackable) {
                    throw new SQLException("Quantity exceeds the stack limit of " + maxStackable + ".");
                }
                if (currentWeight + itemWeight * slot.getQuantity() > maxWeight) {
                    throw new SQLException("Adding this item would exceed the inventory weight limit.");
                }
            }
        }

        if (usedSlots >= unlockedSlots || slot.getSlotNumber() > unlockedSlots) {
            throw new SQLException("No unlocked inventory slots are available.");
        }
    }

    public void deleteInventorySlot(int inventoryId, int slotNumber) throws SQLException {
        inInventoryTransaction(inventoryId, connection -> {
            String sql = "DELETE FROM item_in_inventory WHERE inventory_id = ? AND slot_number = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, inventoryId);
                statement.setInt(2, slotNumber);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("No item found in slot " + slotNumber + ".");
                }
            }
        });
    }

    public void updateInventorySlotQuantity(int inventoryId, int slotNumber, int quantity) throws SQLException {
        inInventoryTransaction(inventoryId, connection -> {
            String sql = "UPDATE item_in_inventory SET quantity = ? WHERE inventory_id = ? AND slot_number = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, quantity);
                statement.setInt(2, inventoryId);
                statement.setInt(3, slotNumber);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("No item found in slot " + slotNumber + ".");
                }
            }
        });
    }

    public void updateInventorySlotEquipped(int inventoryId, int slotNumber, boolean equipped) throws SQLException {
        inInventoryTransaction(inventoryId, connection -> {
            String sql = "UPDATE item_in_inventory SET is_equipped = ? WHERE inventory_id = ? AND slot_number = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setBoolean(1, equipped);
                statement.setInt(2, inventoryId);
                statement.setInt(3, slotNumber);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("No item found in slot " + slotNumber + ".");
                }
            }
        });
    }

    public void updateUnlockedSlots(int inventoryId, int expectedSlots, int updatedSlots) throws SQLException {
        inInventoryTransaction(inventoryId, connection -> {
            String sql = "UPDATE inventory SET unlocked_slots = ? "
                    + "WHERE inventory_id = ? AND unlocked_slots = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, updatedSlots);
                statement.setInt(2, inventoryId);
                statement.setInt(3, expectedSlots);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Inventory slots changed in the database; reload and try again.");
                }
            }
        });
    }

    private void inInventoryTransaction(int inventoryId, SqlOperation operation) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                lockInventory(connection, inventoryId);
                operation.execute(connection);
                recalculateCurrentWeight(connection, inventoryId);
                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }
        }
    }

    private void lockInventory(Connection connection, int inventoryId) throws SQLException {
        String sql = "SELECT inventory_id FROM inventory WHERE inventory_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Inventory not found with ID: " + inventoryId);
                }
            }
        }
    }

    private void recalculateCurrentWeight(Connection connection, int inventoryId) throws SQLException {
        String selectWeightSql = "SELECT COALESCE(SUM(items.weight * item_in_inventory.quantity), 0) "
                + "FROM item_in_inventory JOIN items ON item_in_inventory.item_id = items.item_id "
                + "WHERE item_in_inventory.inventory_id = ?";
        double currentWeight;
        try (PreparedStatement statement = connection.prepareStatement(selectWeightSql)) {
            statement.setInt(1, inventoryId);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                currentWeight = rs.getDouble(1);
            }
        }

        String updateWeightSql = "UPDATE inventory SET current_weight = ? WHERE inventory_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(updateWeightSql)) {
            statement.setDouble(1, currentWeight);
            statement.setInt(2, inventoryId);
            statement.executeUpdate();
        }
    }

    private TechnologyTier parseTechnologyTier(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return TechnologyTier.valueOf(value.trim());
    }

    private HandType parseHandType(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return HandType.valueOf(value.trim());
    }

    @FunctionalInterface
    private interface SqlOperation {
        void execute(Connection connection) throws SQLException;
    }

}
