package org.meridianoutpost.repository;

import org.meridianoutpost.dal.DatabaseConnection;
import org.meridianoutpost.model.EnergyCellsItem;
import org.meridianoutpost.model.HandType;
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
import java.util.List;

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
                        TechnologyTier technologyTier = parseTechnologyTier(rs.getString("technology_tier"));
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
                        HandType handType = parseHandType(rs.getString("hand_type"));
                        TechnologyTier technologyTier = parseTechnologyTier(rs.getString("technology_tier"));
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
                        TechnologyTier technologyTier = parseTechnologyTier(rs.getString("technology_tier"));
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
                        HandType handType = parseHandType(rs.getString("hand_type"));
                        Integer damage = rs.getInt("damage");
                        Integer energyCellsCapacity = rs.getInt("energy_cells_capacity");
                        WeaponItem weaponItem = new WeaponItem(id, name, description, value, weight, itemType, handType, damage, energyCellsCapacity);
                        items.add(weaponItem);
                    }
                }

            }

//            while (rs.next()) {
//                items.add(mapRowToItem(rs));
//            }
        }

        return items;
    }

    private Item mapRowToItem(ResultSet rs) throws SQLException {
        int id = rs.getInt("item_id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        double value = rs.getDouble("value");
        double weight = rs.getDouble("weight");
        ItemType itemType = ItemType.valueOf(rs.getString("item_type"));

        return switch (itemType) {
            case TOOL -> new ToolItem(
                    id, name, description, value, weight, itemType,
                    rs.getInt("durability"),
                    parseHandType(rs.getString("hand_type")),
                    parseTechnologyTier(rs.getString("technology_tier"))
            );
            case PROTECTIVEEQUIPMENT -> new ProtectiveEquipmentItem(
                    id, name, description, value, weight, itemType,
                    rs.getInt("defense"),
                    rs.getInt("heat_resistance"),
                    rs.getInt("cold_resistance"),
                    rs.getDouble("oxygen_tank_capacity"),
                    parseTechnologyTier(rs.getString("technology_tier"))
            );
            case ENERGYCELLS -> new EnergyCellsItem(
                    id, name, description, value, weight, itemType,
                    rs.getDouble("energy_capacity"),
                    rs.getString("energy_cell_type")
            );
            case MEDICALSUPPLIES -> new MedicalItem(
                    id, name, description, value, weight, itemType,
                    rs.getInt("health_gain"),
                    rs.getInt("energy_gain"),
                    rs.getDouble("damage_reduction")
            );
            case SPECIALTECHITEM -> new SpecialTechItem(
                    id, name, description, value, weight, itemType,
                    parseTechnologyTier(rs.getString("technology_tier")),
                    rs.getInt("research_points_required")
            );
            case WEAPON -> new WeaponItem(
                    id, name, description, value, weight, itemType,
                    parseHandType(rs.getString("hand_type")),
                    rs.getInt("damage"),
                    rs.getInt("energy_cells_capacity")
            );
        };
    }

    private HandType parseHandType(String value) {
        return value == null ? null : HandType.valueOf(value);
    }

    private TechnologyTier parseTechnologyTier(String value) {
        return value == null ? null : TechnologyTier.valueOf(value);
    }
}
