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

    public int removeItemFromInventory(int id) throws SQLException {
        String sql = "DELETE FROM item_in_inventory WHERE item_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected;
        }
    }
}
