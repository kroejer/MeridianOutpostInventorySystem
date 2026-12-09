package org.meridianoutpost.cli;

import org.meridianoutpost.model.Inventory;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.model.ItemType;
import org.meridianoutpost.service.InventoryService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class InventoryCli {
    private final Scanner input;
    private final InventoryService service;
    private final List<Item> allItemsList = new ArrayList<>();
    private Inventory inventory = new Inventory();

    public InventoryCli(Scanner input, InventoryService service) {
        this.input = input;
        this.service = service;
    }

    public void run() {
        try {
            addAllItems();
        } catch (SQLException e) {
            System.out.println("Error adding items to itemlist: " + e.getMessage());
        }
        while (true) {
            System.out.println("\n---Inventory Management System---" +
                    "\n1. Show Inventory" +
                    "\n2. Add Item To Inventory" +
                    "\n3. Remove Item From Inventory" +
                    "\n4. Show All Items" +
                    "\n0. Exit");
            try {
                switch (ask("Choose an option")) {
                    case "1" -> showInventory();
                    case "2" -> addItemToInventory();
                    case "3" -> removeItemFromInventory();
                    case "4" -> showAllItems(allItemsList);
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

    public void showInventory() throws SQLException {
        if (inventory.getItems() == null) {
            System.out.println("Inventory is empty.");
            return;
        }
        System.out.println("Current Inventory:");
        for (Item item : inventory.getItems()) {
            System.out.println(item);
        }
    }

    public void addItemToInventory() throws SQLException {
        Integer id = Integer.parseInt(ask("Enter Item ID: "));
        Item item = service.addItemToInventory(id);
        inventory.addItem(item);
    }

    public void removeItemFromInventory() throws SQLException {
        Integer id = Integer.parseInt(ask("Enter Item ID to remove: "));
        int rowsAffected = service.removeItemFromInventory(id);
        if (rowsAffected > 0) {
            System.out.println("Item removed successfully.");
        } else {
            System.out.println("Item not found in inventory.");
        }
        inventory.removeItem(id);
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }

    public void addAllItems() throws SQLException {
        allItemsList.clear();
        allItemsList.addAll(service.findAllItems());
    }

    public void showAllItems(List<Item> allItemsList) throws SQLException {
        if (allItemsList.isEmpty()) {
            System.out.println("No items found in the item list.");
        }
        for (Item item : allItemsList) {
            System.out.println(item.toString());
        }
    }
}
