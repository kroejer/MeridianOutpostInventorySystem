package org.meridianoutpost.cli;

import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.model.EnergyCellsItem;
import org.meridianoutpost.model.HandType;
import org.meridianoutpost.model.ItemType;
import org.meridianoutpost.model.MedicalItem;
import org.meridianoutpost.model.ProtectiveEquipmentItem;
import org.meridianoutpost.model.SpecialTechItem;
import org.meridianoutpost.model.TechnologyTier;
import org.meridianoutpost.model.ToolItem;
import org.meridianoutpost.model.WeaponItem;
import org.meridianoutpost.service.InventoryService;

import java.sql.SQLException;
import java.util.Locale;
import java.util.List;
import java.util.Scanner;

public class InventoryCli {
    private final Scanner input;
    private final InventoryService service;

    public InventoryCli(Scanner input, InventoryService service) {
        this.input = input;
        this.service = service;
    }

    public void run() {
        try {
            service.loadData();
        } catch (SQLException e) {
            System.out.println("Database error while loading data: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.println("\n---Inventory Management System---" +
                    "\n1. Show Inventory" +
                    "\n2. Show All Items" +
                    "\n3. Add Item To Inventory" +
                    "\n4. Remove Item From Inventory" +
                    "\n5. Add available slots" +
                    "\n6. Equip Item" +
                    "\n7. Unequip Item" +
                    "\n8. Show equipped items" +
                    "\n0. Exit");
            try {
                switch (ask("Choose an option")) {
                    case "1" -> showInventory();
                    case "2" -> showAllItems();
                    case "3" -> addItemToInventory();
                    case "4" -> removeItemFromInventory();
                    case "5" -> addAvailableSlots();
                    case "6" -> equipItem();
                    case "7" -> unequipItem();
                    case "8" -> showEquippedItems();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option, please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input, please enter a number.");
            } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException e) {
                System.out.println(e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                return;
            }
        }
    }

    public void showInventory() {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        showInventory(inventoryId);
    }

    public void showInventory(int inventoryId) {
        List<InventorySlot> slots = service.showInventory(inventoryId);

        System.out.println("\n--- Inventory " + inventoryId + " ---");
        if (slots.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        String rowFormat = "%-5s %-28s %5s %-21s %12s %13s %13s %10s%n";
        System.out.printf(Locale.ROOT, rowFormat,
                "Slot", "Name", "Qty", "Type", "Unit value", "Total value", "Unit weight", "Equipped");
        System.out.println("-".repeat(107));
        for (InventorySlot slot : slots) {
            Item item = slot.getItem();
            System.out.printf(Locale.ROOT, rowFormat,
                    slot.getSlotNumber(),
                    truncate(item.getName(), 28),
                    slot.getQuantity(),
                    truncate(formatItemType(item.getItemType()), 21),
                    formatNumber(item.getValue()),
                    formatNumber(item.getValue() == null ? null : item.getValue() * slot.getQuantity()),
                    formatNumber(item.getWeight()),
                    slot.isEquipped() ? "Yes" : "No");
        }
        System.out.printf("Total slots used: %d / %d | Total weight: %.2f / %.2f kg%n",
                slots.size(), service.readUnlockedSlots(inventoryId),
                service.readInventoryWeight(inventoryId), service.readMaxInventoryWeight(inventoryId));
    }

    public void showAllItems() {
        List<Item> items = service.getAllItems();
        System.out.println("\n--- All Items ---");
        if (items.isEmpty()) {
            System.out.println("No items available.");
            return;
        }

        String rowFormat = "%-4s %-26s %-38s %-22s %10s %9s %-52s%n";
        System.out.printf(Locale.ROOT, rowFormat,
                "ID", "Name", "Description", "Type", "Value", "Weight", "Details");
        System.out.println("-".repeat(167));
        for (Item item : items) {
            System.out.printf(Locale.ROOT, rowFormat,
                    item.getId(),
                    truncate(item.getName(), 26),
                    truncate(item.getDescription(), 38),
                    formatItemType(item.getItemType()),
                    formatNumber(item.getValue()),
                    formatNumber(item.getWeight()),
                    truncate(getItemDetails(item), 52));
        }
    }

    private void addItemToInventory() throws SQLException {
        showAllItems();
        if (service.getAllItems().isEmpty()) {
            return;
        }

        int itemId = Integer.parseInt(ask("Enter item ID to add"));
        Item item = service.getItemById(itemId);

        int quantity;
        if (service.isStackable(itemId)) {
            quantity = Integer.parseInt(ask("Enter quantity (max " + service.readStackableAmount(itemId) + ")"));
        } else {
            quantity = 1;
        }

        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        service.addItemToInventory(inventoryId, item, quantity);
        System.out.println("Added " + quantity + "x " + item.getName() + " to inventory.");
    }

    private void removeItemFromInventory() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        showInventory(inventoryId);

        System.out.println();
        int slotNumber = Integer.parseInt(ask("Enter slot number to remove item from"));
        int quantity = service.getQuantityFromSlot(inventoryId, slotNumber);
        if (quantity <= 0) {
            System.out.println("No item found in slot " + slotNumber + ".");
            return;
        }
        if (quantity > 1) {
            int removeAmount = Integer.parseInt(ask("Enter quantity to remove (max " + quantity + ")"));
            service.removeItemFromInventory(inventoryId, slotNumber, removeAmount);
            System.out.println("Removed " + removeAmount + " items from slot " + slotNumber);
        } else {
            service.removeItemFromInventory(inventoryId, slotNumber);
            System.out.println("Removed item from slot " + slotNumber);
        }
    }

    private void addAvailableSlots() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        int additionalSlots = Integer.parseInt(ask("Enter number of additional slots to add"));
        service.addAvailableSlots(inventoryId, additionalSlots);
        System.out.println("Added " + additionalSlots + " slots to inventory " + inventoryId);
    }

    private void equipItem() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        List<InventorySlot> equipableSlots = service.showInventory(inventoryId).stream()
                .filter(InventorySlot::isEquipable)
                .toList();

        System.out.println("\n--- Equipable Items (Inventory " + inventoryId + ") ---");
        if (equipableSlots.isEmpty()) {
            System.out.println("No equipable items are available.");
            return;
        }
        for (InventorySlot slot : equipableSlots) {
            System.out.println(slot);
        }

        System.out.println();
        int slotNumber = Integer.parseInt(ask("Enter slot number to equip item from"));
        System.out.println(service.equipItem(inventoryId, slotNumber));
    }

    private void unequipItem() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        List<InventorySlot> equippedSlots = service.showEquippedItems(inventoryId).stream()
                .filter(InventorySlot::isEquipable)
                .toList();

        System.out.println("\n--- Equipable Items (Inventory " + inventoryId + ") ---");
        if (equippedSlots.isEmpty()) {
            System.out.println("No equipable items are currently equipped.");
            return;
        }

        for (InventorySlot slot : equippedSlots) {
            System.out.println(slot);
        }

        System.out.println();
        int slotNumber = Integer.parseInt(ask("Enter slot number to unequip item from"));
        System.out.println(service.unequipItem(inventoryId, slotNumber));
    }

    private void showEquippedItems() {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        List<InventorySlot> equippedSlots = service.showEquippedItems(inventoryId);

        System.out.println("\n--- Equipped Items (Inventory " + inventoryId + ") ---");
        if (equippedSlots.isEmpty()) {
            System.out.println("No items are currently equipped.");
            return;
        }

        for (InventorySlot slot : equippedSlots) {
            System.out.println(slot);
        }
    }

    private String getItemDetails(Item item) {
        if (item instanceof ToolItem tool) {
            return "Durability: " + tool.getDurability()
                    + ", Hand: " + formatHandType(tool.getHandType())
                    + ", Tier: " + formatTier(tool.getTechnologyTier());
        }
        if (item instanceof ProtectiveEquipmentItem equipment) {
            return "Defense: " + equipment.getDefense()
                    + ", Heat: " + equipment.getHeatResistance()
                    + ", Cold: " + equipment.getColdResistance()
                    + ", O2: " + equipment.getOxygenTankCapacity()
                    + ", Tier: " + formatTier(equipment.getTechTier());
        }
        if (item instanceof EnergyCellsItem energyCells) {
            return "Capacity: " + energyCells.getEnergyCapacity()
                    + ", Cell: " + energyCells.getEnergyCellType();
        }
        if (item instanceof MedicalItem medical) {
            return "Health: " + medical.getHealthGain()
                    + ", Energy: " + medical.getEnergyGain()
                    + ", Damage reduction: " + medical.getDamageReduction();
        }
        if (item instanceof SpecialTechItem specialTech) {
            return "Tier: " + formatTier(specialTech.getTechTier())
                    + ", Research: " + specialTech.getResearchPointsRequired();
        }
        if (item instanceof WeaponItem weapon) {
            return "Hand: " + formatHandType(weapon.getHandType())
                    + ", Tier: " + formatTier(weapon.getTechTier())
                    + ", Damage: " + weapon.getDamage()
                    + ", Cells: " + weapon.getEnergyCellsCapacity();
        }
        return "-";
    }

    private String formatItemType(ItemType itemType) {
        return switch (itemType) {
            case TOOL -> "Tool";
            case PROTECTIVEEQUIPMENT -> "Protective equipment";
            case ENERGYCELLS -> "Energy cells";
            case MEDICALSUPPLIES -> "Medical supplies";
            case SPECIALTECHNOLOGY -> "Special technology";
            case WEAPON -> "Weapon";
        };
    }

    private String formatHandType(HandType handType) {
        if (handType == null) {
            return "-";
        }
        return switch (handType) {
            case MAIN_HAND -> "Main hand";
            case OFF_HAND -> "Off hand";
            case TWO_HANDED -> "Two-handed";
        };
    }

    private String formatTier(TechnologyTier tier) {
        return tier == null ? "-" : tier.name().substring("TIER".length());
    }

    private String formatNumber(Double value) {
        return value == null ? "-" : String.format(Locale.ROOT, "%.2f", value);
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value == null ? "-" : value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }
}
