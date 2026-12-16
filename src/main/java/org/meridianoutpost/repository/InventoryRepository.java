package org.meridianoutpost.repository;

import org.meridianoutpost.dal.DatabaseConnection;
import org.meridianoutpost.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Repository-lag der står for al databasekommunikation og mapping til modelobjekter.
public class InventoryRepository {

    // Henter alle items fra databasen og opretter den rigtige subklasse ud fra item_type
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
                // Konverter tekstværdier fra databasen til enums, hvis de findes
                String handTypeStr = rs.getString("hand_type");
                HandType handType = (handTypeStr != null && !handTypeStr.isBlank()) ? HandType.valueOf(handTypeStr.trim()) : null;
                String technologyTierStr = rs.getString("technology_tier");
                TechnologyTier technologyTier = (technologyTierStr != null && !technologyTierStr.isBlank()) ? TechnologyTier.valueOf(technologyTierStr.trim()) : null;

                // Opret den konkrete Item-subklasse afhængigt af varetypen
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
                        items.add(new ToolItem(id, name, description, value, weight, ItemType.TOOL,
                                maxStackable, durability, handType, technologyTier));
                    }
                    case "SPECIALTECHITEM", "SPECIALTECHNOLOGY" -> {
                        Integer researchPointsRequired = rs.getInt("research_points_required");
                        items.add(new SpecialTechItem(id, name, description, value, weight, ItemType.SPECIALTECHNOLOGY,
                                maxStackable, technologyTier, researchPointsRequired));
                    }
                    case "WEAPON" -> {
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

    // Henter alle inventories og tilhørende slots fra databasen og kobler dem med indlæste items
    public Map<Integer, Inventory> loadAllInventories(Map<Integer, Item> itemsById) throws SQLException {
        Map<Integer, List<InventorySlot>> slotsByInventoryId = new HashMap<>();
        Map<Integer, Inventory> inventories = new LinkedHashMap<>();

        String slotsSql = "SELECT inventory_id, item_id, quantity, slot_number, is_equipped FROM item_in_inventory ORDER BY slot_number ASC";
        String inventorySql = "SELECT inventory_id, max_weight, unlocked_slots FROM inventory ORDER BY inventory_id ASC";

        try (Connection connection = DatabaseConnection.getConnection()) {
            // 1. Indlæs først alle slots og gruppér dem efter inventory_id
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

            // 2. Indlæs derefter selve inventories og tilknyt deres slots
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

    // Indsætter et nyt slot i et inventory i databasen
    public void insertSlot(int inventoryId, InventorySlot slot) throws SQLException {
        String sql = "INSERT INTO item_in_inventory (inventory_id, item_id, quantity, slot_number, is_equipped) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            statement.setInt(2, slot.getItem().getId());
            statement.setInt(3, slot.getQuantity());
            statement.setInt(4, slot.getSlotNumber());
            statement.setInt(5, toEquippedCode(slot));
            statement.executeUpdate();
        }
    }

    // Opdaterer antallet (quantity) på et eksisterende slot i databasen
    public void updateSlotQuantity(int inventoryId, int slotNumber, int quantity) throws SQLException {
        String sql = "UPDATE item_in_inventory SET quantity = ? WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, inventoryId);
            statement.setInt(3, slotNumber);
            statement.executeUpdate();
        }
    }

    // Sletter et slot fra et inventory i databasen
    public void deleteSlot(int inventoryId, int slotNumber) throws SQLException {
        String sql = "DELETE FROM item_in_inventory WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryId);
            statement.setInt(2, slotNumber);
            statement.executeUpdate();
        }
    }

    // Opdaterer om et item i et slot er udstyret i databasen
    public void updateSlotEquipped(int inventoryId, InventorySlot slot) throws SQLException {
        String sql = "UPDATE item_in_inventory SET is_equipped = ? WHERE inventory_id = ? AND slot_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, toEquippedCode(slot));
            statement.setInt(2, inventoryId);
            statement.setInt(3, slot.getSlotNumber());
            statement.executeUpdate();
        }
    }

    // Opdaterer antallet af oplåste slots på et inventory i databasen
    public void updateUnlockedSlots(int inventoryId, int unlockedSlots) throws SQLException {
        String sql = "UPDATE inventory SET unlocked_slots = ? WHERE inventory_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, unlockedSlots);
            statement.setInt(2, inventoryId);
            statement.executeUpdate();
        }
    }

    // Gemmer samtlige inventories og deres slots samlet i én transaktion
    public void saveAllInventories(Collection<Inventory> inventories) throws SQLException {
        String updateInventorySql = "UPDATE inventory SET max_weight = ?, unlocked_slots = ? WHERE inventory_id = ?";
        String deleteSlotsSql = "DELETE FROM item_in_inventory WHERE inventory_id = ?";
        String insertSlotSql = "INSERT INTO item_in_inventory (inventory_id, item_id, quantity, slot_number, is_equipped) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            // Slå auto-commit fra så alt enten gemmes samlet eller rulles tilbage ved fejl
            connection.setAutoCommit(false);
            try (PreparedStatement updateInventoryStmt = connection.prepareStatement(updateInventorySql);
                 PreparedStatement deleteSlotsStmt = connection.prepareStatement(deleteSlotsSql);
                 PreparedStatement insertSlotStmt = connection.prepareStatement(insertSlotSql)) {

                for (Inventory inventory : inventories) {
                    updateInventoryStmt.setDouble(1, inventory.getMaxWeight());
                    updateInventoryStmt.setInt(2, inventory.getUnlockedSlots());
                    updateInventoryStmt.setInt(3, inventory.getId());
                    updateInventoryStmt.executeUpdate();

                    // Erstat alle eksisterende slots for dette inventory med den aktuelle tilstand
                    deleteSlotsStmt.setInt(1, inventory.getId());
                    deleteSlotsStmt.executeUpdate();

                    for (InventorySlot slot : inventory.getSlots()) {
                        insertSlotStmt.setInt(1, inventory.getId());
                        insertSlotStmt.setInt(2, slot.getItem().getId());
                        insertSlotStmt.setInt(3, slot.getQuantity());
                        insertSlotStmt.setInt(4, slot.getSlotNumber());
                        insertSlotStmt.setInt(5, toEquippedCode(slot));
                        insertSlotStmt.addBatch();
                    }
                    insertSlotStmt.executeBatch();
                }

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Konverterer udstyrsstatus og håndtype til databasens talkode (0 = ikke udstyret, 1-3 = udstyrsplads)
    private int toEquippedCode(InventorySlot slot) {
        if (!slot.isEquipped()) {
            return 0;
        }
        HandType handType = slot.getItem().getHandType();
        if (handType == null) {
            return 1;
        }
        return switch (handType) {
            case MAIN_HAND -> 1;
            case OFF_HAND -> 2;
            case TWO_HANDED -> 3;
        };
    }
}
