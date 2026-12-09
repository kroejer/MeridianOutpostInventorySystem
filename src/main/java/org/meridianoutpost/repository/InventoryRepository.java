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
                            items.add(item);
                        }
                        case "SPECIALTECHNOLOGY" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            int researchPointsRequired = rs.getInt("research_points_required");
                            SpecialTechItem item = new SpecialTechItem(id, name, description, value, weight, itemType, tier, researchPointsRequired);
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
                            return item;
                        }
                        case "SPECIALTECHNOLOGY" -> {
                            int id = rs.getInt("item_id");
                            String name = rs.getString("name");
                            String description = rs.getString("description");
                            double value = rs.getDouble("value");
                            double weight = rs.getDouble("weight");
                            ItemType itemType = ItemType.valueOf(rs.getString("item_type"));
                            TechnologyTier tier = TechnologyTier.valueOf(rs.getString("technology_tier"));
                            int researchPointsRequired = rs.getInt("research_points_required");
                            SpecialTechItem item = new SpecialTechItem(id, name, description, value, weight, itemType, tier, researchPointsRequired);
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
                    Double currentWeight = rs.getDouble("current_weight");
                    Double maxWeight = rs.getDouble("max_weight");
                    int unlockedSlots = rs.getInt("unlocked_slots");
                    List<InventorySlot> slots = new ArrayList<>();
                    inventory = new Inventory(inventoryId, currentWeight, maxWeight, unlockedSlots, slots);
                }
            }
        }
        if (inventory == null) {
            return null;
        }

        //Opret item
        String itemSql = "SELECT * FROM item_in_inventory WHERE inventory_id = ?";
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
}
