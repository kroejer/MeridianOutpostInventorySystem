package org.meridianoutpost.cli;

import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.service.InventoryService;

import java.sql.SQLException;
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
        boolean dataLoaded = false;
        try {
            service.loadData();
            dataLoaded = true;
        } catch (SQLException e) {
            System.out.println("Database error while loading data: " + e.getMessage());
            return;
        }

        try {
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
                } catch (java.util.NoSuchElementException e) {
                    return;
                }
            }
        } finally {
            if (dataLoaded) {
                try {
                    service.saveData();
                    System.out.println("Inventory data saved to database.");
                } catch (SQLException e) {
                    System.out.println("Database error while saving data: " + e.getMessage());
                }
            }
        }
    }

    private void unequipItem() {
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

    private void equipItem() {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        showInventory(inventoryId);

        System.out.println();
        int slotNumber = Integer.parseInt(ask("Enter slot number to equip item from"));
        System.out.println(service.equipItem(inventoryId, slotNumber));
    }

    private void addAvailableSlots() {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        int additionalSlots = Integer.parseInt(ask("Enter number of additional slots to add"));
        service.addAvailableSlots(inventoryId, additionalSlots);
        System.out.println("Added " + additionalSlots + " slots to inventory " + inventoryId);
    }

    private void removeItemFromInventory() {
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

    private void addItemToInventory() {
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

        for (InventorySlot slot : slots) {
            System.out.println(slot);
        }
        System.out.printf("Total slots used: %d / %d | Total weight: %.2f kg%n",
                slots.size(), service.readUnlockedSlots(inventoryId), service.readInventoryWeight(inventoryId));
    }

    public void showAllItems() {
        List<Item> items = service.getAllItems();
        System.out.println("\n--- All Items ---");
        if (items.isEmpty()) {
            System.out.println("No items available.");
            return;
        }

        for (Item item : items) {
            System.out.println(item);
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }
}
