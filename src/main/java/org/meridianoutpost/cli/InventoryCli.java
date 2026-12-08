package org.meridianoutpost.cli;

import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.service.InventoryService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InventoryCli {
    private final Scanner input;
    private final InventoryService service;
    private final List<Item> items = new ArrayList<>();

    public InventoryCli(Scanner input, InventoryService service) {
        this.input = input;
        this.service = service;
    }

    public void run() {
        try {
            addAllItems();
        } catch (SQLException e) {
            System.out.println("Database error while loading items: " + e.getMessage());
        }

        while (true) {
            System.out.println("\n---Inventory Management System---" +
                    "\n1. Show Inventory" +
                    "\n2. Show All Items" +
                    "\n3. Add Item To Inventory" +
                    "\n4. Remove Item From Inventory" +
                    "\n5. Add available slots" +
                    "\n6. Equip Item" +
                    "\n0. Exit");
            try {
                switch (ask("Choose an option")) {
//                    case "1" -> showInventory();  //forstår ikke
                    case "2" -> showAllItems();
                    case "3" -> addItemToInventory();
//                    case "4" -> removeItemFromInventory();  //kan ikke laves uden at vise inventory
                    case "5" -> addAvailableSlots();
//                    case "6" -> equipItem();   //kan ikke laves uden at vise inventory
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option, please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input, please enter a number.");
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                System.out.println(e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                return;
            }
        }
    }

    private void equipItem() throws SQLException {

    }

    private void addAvailableSlots() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        int additionalSlots = Integer.parseInt(ask("Enter number of additional slots to add"));
        service.addAvailableSlots(inventoryId, additionalSlots);
        System.out.println("Added " + additionalSlots + " slots to inventory " + inventoryId);
    }

    private void removeItemFromInventory() throws SQLException {

    }

    private void addItemToInventory() throws SQLException {
        showAllItems();
        if (items.isEmpty()) {
            return;
        }

        int itemId = Integer.parseInt(ask("Enter item ID to add"));
        Item item = service.getItemById(itemId);

        int quantity;
        if (service.isStackable(itemId)){
            quantity = Integer.parseInt(ask("Enter quantity (max " + service.readStackableAmount(itemId) + ")"));
        } else {
            quantity = 1;
        }

        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        service.addItemToInventory(inventoryId, item, quantity);
        System.out.println("Added " + quantity + "x " + item.getName() + " to inventory.");
    }

    public void showInventory() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        List<InventorySlot> slots = service.getInventorySlots(inventoryId);

        System.out.println("\n--- Inventory " + inventoryId + " ---");
        if (slots.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }

        double totalWeight = 0;
        for (InventorySlot slot : slots) {
            System.out.println(slot);
            totalWeight += slot.getTotalWeight();
        }
        System.out.printf("Total slots used: %d | Total weight: %.2f kg%n", slots.size(), totalWeight);
    }

    public void showAllItems() {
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

    public void addAllItems() throws SQLException {
        items.clear();
        items.addAll(service.getAllItems());
    }
}
