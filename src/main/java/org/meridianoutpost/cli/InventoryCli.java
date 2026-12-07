package org.meridianoutpost.cli;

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
    private final List<Item> inventory = new ArrayList<>();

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
                    "\n3. Add Item" +
                    "\n4. Remove Item" +
                    "\n0. Exit");
            try {
                switch (ask("Choose an option")) {
                    case "1" -> showInventory();
                    case "2" -> showAllItems();
                    case "3" -> addItem();
//                    case "4" -> removeItem();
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

    public void showInventory() {
        System.out.println("\n--- Inventory ---");
        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty.");
            return;
        }

        double totalWeight = 0;
        for (Item item : inventory) {
            System.out.println(item);
            if (item.getWeight() != null) {
                totalWeight += item.getWeight();
            }
        }
        System.out.printf("Total items: %d | Total weight: %.2f kg%n", inventory.size(), totalWeight);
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

    public void addItem() throws SQLException {
        String name = ask("Enter item name");
        String description = ask("Enter item description");
        Double value = Double.parseDouble(ask("Enter item value"));
        Double weight = Double.parseDouble(ask("Enter item weight"));
        String itemType = ask("Enter item type (TOOL, WEAPON, SPECIAL_TECH)");
        service.addItem(name, description, value, weight, itemType);
        System.out.println("Item added successfully.");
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
