package org.meridianoutpost.cli;

import org.meridianoutpost.model.ItemType;
import org.meridianoutpost.service.InventoryService;

import java.sql.SQLException;
import java.util.Scanner;

public class InventoryCli {
    private final Scanner input;
    private final InventoryService service;

    public InventoryCli(Scanner input, InventoryService service) {
        this.input = input;
        this.service = service;
    }

    public void run() {
        while (true) {
            System.out.println("\n---Inventory Management System---" +
                    "\n1. Show Inventory" +
                    "\n2. Add Item" +
                    "\n3. Remove Item" +
                    "\n0. Exit");
            try {
                switch (ask("Choose an option")) {
                    case "1" -> showInventory();
                    case "2" -> addItem();
                    //case "3" -> removeItem();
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
}
