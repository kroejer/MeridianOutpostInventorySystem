package org.meridianoutpost.repository;

import org.meridianoutpost.dal.DatabaseConnection;
import org.meridianoutpost.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InventoryRepository {

    /**
     * Henter alle varer fra databasen og opretter den konkrete varetype for hver række.
     *
     * @return en liste med alle fundne varer
     * @throws SQLException hvis databasen ikke kan læses
     */
    public List<Item> findAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    switch(rs.getString("item_type")) {
                        case "TOOL" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            int durability = rs.getInt("durability");
                            HandType handType = HandType.valueOf(rs.getString("hand_type"));
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            ToolItem item = new ToolItem(id, name, description, value, weight, itemType, durability, handType, tier);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            items.add(item);
                        }
                        case "PROTECTIVEEQUIPMENT" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            int defense = rs.getInt("defense");
                            int heatResistance = rs.getInt("heat_resistance");
                            int coldResistance = rs.getInt("cold_resistance");
                            double oxygenTankCapacity = rs.getDouble("oxygen_tank_capacity");
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            ProtectiveEquipmentItem item = new ProtectiveEquipmentItem(id, name, description, value, weight, itemType, defense, heatResistance, coldResistance, oxygenTankCapacity, tier);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            items.add(item);
                        }
                        case "ENERGYCELLS" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            double energyCapacity = rs.getDouble("energy_capacity");
                            String energyCellType = rs.getString("energy_cell_type");
                            EnergyCellsItem item = new EnergyCellsItem(id, name, description, value, weight, itemType, energyCapacity, energyCellType);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            items.add(item);
                        }
                        case "MEDICALSUPPLIES" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            int healthGain = rs.getInt("health_gain");
                            int energyGain = rs.getInt("energy_gain");
                            double damageReduction = rs.getDouble("damage_reduction");
                            MedicalItem item = new MedicalItem(id, name, description, value, weight, itemType, healthGain, energyGain, damageReduction);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            items.add(item);
                        }
                        case "SPECIALTECHITEM", "SPECIALTECHNOLOGY" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.SPECIALTECHNOLOGY;
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            int researchPointsRequired = rs.getInt("research_points_required");
                            SpecialTechItem item = new SpecialTechItem(id, name, description, value, weight, itemType, tier, researchPointsRequired);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            items.add(item);
                        }
                        case "WEAPON" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            HandType handType = HandType.valueOf(rs.getString("hand_type"));
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            int damage = rs.getInt("damage");
                            int energyCellsCapacity = rs.getInt("energy_cells_capacity");
                            WeaponItem item = new WeaponItem(id, name, description, value, weight, itemType, handType, tier, damage, energyCellsCapacity);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            items.add(item);
                        }
                    }
                }
            }
        return items;
    }

    /**
     * Henter én vare ud fra dens item-ID og opretter objektet med den rette varetype.
     *
     * @param serachedId ID på varen, der skal findes
     * @return den fundne vare, eller {@code null} hvis varen ikke findes
     * @throws SQLException hvis databasen ikke kan læses eller varetypen er ugyldig
     */
    public Item findItemById(int serachedId) throws SQLException {
        String sql = "SELECT * FROM items WHERE item_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, serachedId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    // Initialize the item based on its type
                    switch (rs.getString("item_type")) {
                        case "TOOL" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            int durability = rs.getInt("durability");
                            HandType handType = HandType.valueOf(rs.getString("hand_type"));
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            ToolItem item = new ToolItem(id, name, description, value, weight, itemType, durability, handType, tier);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            return item;
                        }
                        case "PROTECTIVEEQUIPMENT" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            int defense = rs.getInt("defense");
                            int heatResistance = rs.getInt("heat_resistance");
                            int coldResistance = rs.getInt("cold_resistance");
                            double oxygenTankCapacity = rs.getDouble("oxygen_tank_capacity");
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            ProtectiveEquipmentItem item = new ProtectiveEquipmentItem(id, name, description, value, weight, itemType, defense, heatResistance, coldResistance, oxygenTankCapacity, tier);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            return item;
                        }
                        case "ENERGYCELLS" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            double energyCapacity = rs.getDouble("energy_capacity");
                            String energyCellType = rs.getString("energy_cell_type");
                            EnergyCellsItem item = new EnergyCellsItem(id, name, description, value, weight, itemType, energyCapacity, energyCellType);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            return item;
                        }
                        case "MEDICALSUPPLIES" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            int healthGain = rs.getInt("health_gain");
                            int energyGain = rs.getInt("energy_gain");
                            double damageReduction = rs.getDouble("damage_reduction");
                            MedicalItem item = new MedicalItem(id, name, description, value, weight, itemType, healthGain, energyGain, damageReduction);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            return item;
                        }
                        case "SPECIALTECHITEM", "SPECIALTECHNOLOGY" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.SPECIALTECHNOLOGY;
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            int researchPointsRequired = rs.getInt("research_points_required");
                            SpecialTechItem item = new SpecialTechItem(id, name, description, value, weight, itemType, tier, researchPointsRequired);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            return item;
                        }
                        case "WEAPON" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            HandType handType = HandType.valueOf(rs.getString("hand_type"));
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            int damage = rs.getInt("damage");
                            int energyCellsCapacity = rs.getInt("energy_cells_capacity");
                            WeaponItem item = new WeaponItem(id, name, description, value, weight, itemType, handType, tier, damage, energyCellsCapacity);
                            item.setMaxStackable(rs.getInt("max_stackable"));
                            return item;
                        }
                        default -> throw new SQLException("Unknown item type: " + rs.getString("item_type"));
                    }
                }
            }
        }
        return null;
    }

    /**
     * Fjerner en vare fra inventory-tabellen ud fra dens item-ID.
     *
     * @param id ID på varen, der skal fjernes
     * @return antal rækker, der blev påvirket af operationen
     * @throws SQLException hvis databasen ikke kan opdatere inventory
     */
    public int removeItemFromInventory(int id) throws SQLException {
        String sql = "DELETE FROM item_in_inventory WHERE item_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected;
        }
    }

    /**
     * Henter en inventory med dens grundlæggende oplysninger og tilhørende vare-slots.
     *
     * @param id ID på inventory, der skal findes
     * @return den fundne inventory med slots, eller {@code null} hvis den ikke findes eller databasen fejler
     */
    public Inventory findInventoryById(int id) throws SQLException {
        String inventorySql = "SELECT * FROM inventory WHERE inventory_id = ?";
        Inventory inventory = null;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(inventorySql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    int inventoryId = rs.getInt("inventory_id");
                    Double maxWeight = rs.getDouble("max_weight");
                    int unlockedSlots = rs.getInt("unlocked_slots");
                    List<InventorySlot> slots = new ArrayList<>();
                    inventory = new Inventory(inventoryId, 0.0, maxWeight, unlockedSlots, slots);
                }
            }
        }
        if (inventory == null) {
            return null;
        }

        //Opret item
        String itemSql = "SELECT * FROM item_in_inventory WHERE inventory_id = ? ORDER BY slot_number ASC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(itemSql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int itemId = rs.getInt("item_id");
                    Item item = findItemById(itemId);
                    if (item != null) {
                        InventorySlot slot = new InventorySlot(item, rs.getInt("quantity"), rs.getInt("slot_number"), rs.getBoolean("is_equipped"));
                        inventory.addSlot(slot);
                    }
                }
                return inventory;
            }
        }
    }

    public void addItemToInventory(int inventoryId, int itemId, int quantity, int slotNumber,
                                   double currentWeight) throws SQLException {
        String insertSql = "INSERT INTO item_in_inventory (inventory_id, item_id, quantity, slot_number) VALUES (?, ?, ?, ?)";
        String updateWeightSql = "UPDATE inventory SET current_weight = ? WHERE inventory_id = ?";
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                    statement.setInt(1, inventoryId);
                    statement.setInt(2, itemId);
                    statement.setInt(3, quantity);
                    statement.setInt(4, slotNumber);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Failed to add item to inventory.");
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(updateWeightSql)) {
                    statement.setDouble(1, currentWeight);
                    statement.setInt(2, inventoryId);
                    statement.executeUpdate();
                }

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
}
