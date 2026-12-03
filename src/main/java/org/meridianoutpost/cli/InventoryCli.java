package org.meridianoutpost.cli;

import org.meridianoutpost.manager.InventoryManager;
import org.meridianoutpost.model.HandType;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.model.TechnologyTier;
import org.meridianoutpost.service.InventoryService;

import java.sql.SQLException;
import java.util.Scanner;

public class InventoryCli {
    private final Scanner input;
    private final InventoryService service;
    private final InventoryManager inventoryManager;

    public InventoryCli(Scanner input, InventoryService service, InventoryManager inventoryManager) {
        this.input = input;
        this.service = service;
        this.inventoryManager = inventoryManager;
    }

    public void run() {
        while (true) {
            System.out.println("\n---Inventory Management System---" +
                    "\n1. Show Inventory" +
                    "\n2. Add Item" +
                    "\n3. Add Item Menu" +
                    "\n0. Exit");
            try {
                switch (ask("Choose an option")) {
                    case "1" -> showInventory();
                    case "2" -> addItem();
                    case "3" -> addItemMenu();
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

    public void addItemMenu() {
        System.out.println("\n--- Tilføj Item ---");
        System.out.println("Vælg item-type:");
        System.out.println("1. Værktøj (Tool)");
        System.out.println("2. Våben (Weapon)");
        System.out.println("3. Beskyttelsesudstyr (Protective Equipment)");
        System.out.println("4. Energiceller (Energy Cells)");
        System.out.println("5. Medicinsk udstyr (Medical Supplies)");
        System.out.println("6. Specialteknologi (Special Tech Item)");
        System.out.println("0. Annuller");

        int typeChoice = Integer.parseInt(ask("Type (0-6)"));
        if (typeChoice == 0) {
            System.out.println("Tilføjelse annulleret.");
            return;
        }
        if (typeChoice < 1 || typeChoice > 6) {
            throw new IllegalArgumentException("Ugyldigt valg. Vælg et tal mellem 0 og 6.");
        }

        String name = ask("Navn");
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Navn må ikke være tomt.");
        }
        String description = ask("Beskrivelse");
        if (description.isEmpty()) {
            throw new IllegalArgumentException("Beskrivelse må ikke være tom.");
        }
        double value = Double.parseDouble(ask("Værdi"));
        if (value < 0) {
            throw new IllegalArgumentException("Værdi må ikke være negativ.");
        }
        double weight = Double.parseDouble(ask("Vægt pr. stk. (i gram)"));
        if (weight < 0) {
            throw new IllegalArgumentException("Vægt må ikke være negativ.");
        }
        int quantity = Integer.parseInt(ask("Antal"));
        if (quantity < 1) {
            throw new IllegalArgumentException("Antal skal være mindst 1.");
        }

        Item newItem = switch (typeChoice) {
            case 1 -> readAndCreateToolItem(name, description, value, weight);
            case 2 -> throw new UnsupportedOperationException("Våben er ikke implementeret endnu.");
            case 3 -> throw new UnsupportedOperationException("Beskyttelsesudstyr er ikke implementeret endnu.");
            case 4 -> throw new UnsupportedOperationException("Energiceller er ikke implementeret endnu.");
            case 5 -> throw new UnsupportedOperationException("Medicinsk udstyr er ikke implementeret endnu.");
            case 6 -> throw new UnsupportedOperationException("Specialteknologi er ikke implementeret endnu.");
            default -> throw new IllegalStateException("Uventet valg: " + typeChoice);
        };

        inventoryManager.addItem(newItem, quantity);
        System.out.println("Tilføjede " + quantity + "x " + newItem.getName() + " (ID: " + newItem.getId() + ", Type: " + newItem.getItemType() + ") til inventory.");
    }

    private Item readAndCreateToolItem(String name, String description, double value, double weight) {
        int durability = Integer.parseInt(ask("Holdbarhed (durability)"));
        if (durability < 0) {
            throw new IllegalArgumentException("Holdbarhed må ikke være negativ.");
        }
        HandType handType = HandType.valueOf(ask("Håndtype (MAIN_HAND, OFF_HAND, TWO_HANDED)").toUpperCase());
        TechnologyTier tier = TechnologyTier.valueOf(ask("Teknologi-tier (TIER1, TIER2, TIER3, TIER4, TIER5)").toUpperCase());
        return inventoryManager.createToolItem(name, description, value, weight, durability, handType, tier);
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
