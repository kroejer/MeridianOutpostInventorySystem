package org.meridianoutpost.cli;

import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.model.ItemType;
import org.meridianoutpost.service.InventoryService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Konsolbaseret brugerflade (CLI) der håndterer menuer, brugerinput og formateret udskrift.
public class InventoryCli {
    // Fast bredde og skillelinjer til ensartet konsol-layout
    private static final int LINE_WIDTH = 92;
    private static final String DOUBLE_LINE = "=".repeat(LINE_WIDTH);
    private static final String SINGLE_LINE = "-".repeat(LINE_WIDTH);

    private final Scanner input;
    private final InventoryService service;

    public InventoryCli(Scanner input, InventoryService service) {
        this.input = input;
        this.service = service;
    }

    // Indlæser data fra databasen og kører hovedmenuen indtil brugeren afslutter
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
                // Fanger ugyldigt talinput på tværs af alle menupunkter
                System.out.println("Invalid input, please enter a number.");
            } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException e) {
                // Viser validerings- og forretningsfejl fra model- og servicelaget
                System.out.println(e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error while saving changes: " + e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                // Afslutter pænt, hvis inputstrømmen lukkes (f.eks. EOF)
                return;
            }
        }
    }

    // Viser udstyrede items for et inventory og lader brugeren afudstyre et valgt slot
    private void unequipItem() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        List<InventorySlot> equippedSlots = service.showEquippedItems(inventoryId);

        if (!printSlotSection("EQUIPPED ITEMS (INVENTORY #" + inventoryId + ")", equippedSlots,
                "No items are currently equipped.")) {
            return;
        }

        System.out.println();
        int slotNumber = Integer.parseInt(ask("Enter slot number to unequip item from"));
        System.out.println(service.unequipItem(inventoryId, slotNumber));
    }

    // Viser alle aktuelt udstyrede items for et valgt inventory
    private void showEquippedItems() {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        List<InventorySlot> equippedSlots = service.showEquippedItems(inventoryId);

        printSlotSection("EQUIPPED ITEMS (INVENTORY #" + inventoryId + ")", equippedSlots,
                "No items are currently equipped.");
    }

    // Viser items der kan udstyres og lader brugeren udstyre et valgt slot
    private void equipItem() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        List<InventorySlot> equipableSlots = service.showEquipableItems(inventoryId);

        if (!printSlotSection("EQUIPABLE ITEMS (INVENTORY #" + inventoryId + ")", equipableSlots,
                "No equipable items available in inventory.")) {
            return;
        }

        System.out.println();
        int slotNumber = Integer.parseInt(ask("Enter slot number to equip item from"));
        System.out.println(service.equipItem(inventoryId, slotNumber));
    }

    // Beder om inventory ID og antal ekstra slots, der skal låses op
    private void addAvailableSlots() throws SQLException {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        int additionalSlots = Integer.parseInt(ask("Enter number of additional slots to add"));
        service.addAvailableSlots(inventoryId, additionalSlots);
        System.out.println("Added " + additionalSlots + " slots to inventory " + inventoryId);
    }

    // Viser et inventory og fjerner enten hele slottet eller et valgt antal fra en stack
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
        // Spørg kun om antal, hvis slottet indeholder mere end ét item
        if (quantity > 1) {
            int removeAmount = Integer.parseInt(ask("Enter quantity to remove (max " + quantity + ")"));
            service.removeItemFromInventory(inventoryId, slotNumber, removeAmount);
            System.out.println("Removed " + removeAmount + " items from slot " + slotNumber);
        } else {
            service.removeItemFromInventory(inventoryId, slotNumber);
            System.out.println("Removed item from slot " + slotNumber);
        }
    }

    // Viser alle items og tilføjer brugerens valgte item og antal til et inventory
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

    // Beder om inventory ID og udskriver det tilhørende inventory
    public void showInventory() {
        int inventoryId = Integer.parseInt(ask("Enter inventory ID"));
        showInventory(inventoryId);
    }

    // Udskriver alle slots samt samlet plads- og vægtstatus for et inventory
    public void showInventory(int inventoryId) {
        List<InventorySlot> slots = service.showInventory(inventoryId);

        printHeader("INVENTORY #" + inventoryId);
        if (slots.isEmpty()) {
            System.out.println("  Inventory is empty.");
        } else {
            for (int i = 0; i < slots.size(); i++) {
                printSlot(slots.get(i));
                if (i < slots.size() - 1) {
                    System.out.println(SINGLE_LINE);
                }
            }
        }
        System.out.println(DOUBLE_LINE);
        System.out.printf("  Total Slots: %d / %d   |   Total Weight: %.2f / %.2f kg%n",
                slots.size(),
                service.readUnlockedSlots(inventoryId),
                service.readInventoryWeight(inventoryId),
                service.readMaxWeight(inventoryId));
        System.out.println(DOUBLE_LINE);
    }

    // Udskriver hele varekataloget grupperet efter kategori (ItemType)
    public void showAllItems() {
        List<Item> items = service.getAllItems();
        printHeader("ALL ITEMS");
        if (items.isEmpty()) {
            System.out.println("  No items available.");
            System.out.println(DOUBLE_LINE);
            return;
        }

        // Gruppér items efter type i den rækkefølge de forekommer
        Map<ItemType, List<Item>> grouped = new LinkedHashMap<>();
        for (Item item : items) {
            grouped.computeIfAbsent(item.getItemType(), ignored -> new ArrayList<>()).add(item);
        }

        for (Map.Entry<ItemType, List<Item>> entry : grouped.entrySet()) {
            String category = entry.getKey() != null
                    ? entry.getKey().getDisplayName().toUpperCase()
                    : "OTHER";
            System.out.println("\n[ " + category + " ]");
            System.out.println(SINGLE_LINE);

            List<Item> categoryItems = entry.getValue();
            for (int i = 0; i < categoryItems.size(); i++) {
                printItem(categoryItems.get(i));
                if (i < categoryItems.size() - 1) {
                    System.out.println();
                }
            }
        }
        System.out.println(DOUBLE_LINE);
    }

    // Udskriver en sektion med slots og returnerer false, hvis listen er tom
    private boolean printSlotSection(String title, List<InventorySlot> slots, String emptyMessage) {
        printHeader(title);
        if (slots.isEmpty()) {
            System.out.println("  " + emptyMessage);
            System.out.println(DOUBLE_LINE);
            return false;
        }

        for (int i = 0; i < slots.size(); i++) {
            printSlot(slots.get(i));
            if (i < slots.size() - 1) {
                System.out.println(SINGLE_LINE);
            }
        }
        System.out.println(DOUBLE_LINE);
        return true;
    }

    // Udskriver detaljer og statistikker for ét item i kataloget
    private void printItem(Item item) {
        double value = item.getValue() != null ? item.getValue() : 0.0;
        double weight = item.getWeight() != null ? item.getWeight() : 0.0;
        System.out.printf("  #%-3d %-25s | Value: %8.2f cr | Weight: %6.2f kg | Max Stack: %2d%n",
                item.getId(), item.getName(), value, weight, item.getMaxStackable());
        System.out.printf("       Desc  : %s%n", item.getDescription());
        String stats = item.getStatsSummary();
        if (!stats.isEmpty()) {
            System.out.printf("       Stats : %s%n", stats);
        }
    }

    // Udskriver detaljer for ét inventory-slot inkl. samlet vægt, værdi og udstyrsstatus
    private void printSlot(InventorySlot slot) {
        Item item = slot.getItem();
        double unitValue = item.getValue() != null ? item.getValue() : 0.0;
        double totalValue = unitValue * slot.getQuantity();
        String typeLabel = item.getItemType() != null ? item.getItemType().getDisplayName() : "Unknown";
        String equippedTag = "";
        if (slot.isEquipped()) {
            String equipSlot = item.getEquipSlotLabel();
            equippedTag = equipSlot.isEmpty() ? " | [EQUIPPED]" : " | [EQUIPPED: " + equipSlot + "]";
        }

        System.out.printf("  Slot %2d | %-25s | Qty: %2d | Weight: %6.2f kg | Value: %8.2f cr%s%n",
                slot.getSlotNumber(), item.getName(), slot.getQuantity(), slot.getTotalSlotWeight(), totalValue, equippedTag);
        System.out.printf("            Type  : %s (Item #%d, Max Stack: %d)%n",
                typeLabel, item.getId(), item.getMaxStackable());
        System.out.printf("            Desc  : %s%n", item.getDescription());
        String stats = item.getStatsSummary();
        if (!stats.isEmpty()) {
            System.out.printf("            Stats : %s%n", stats);
        }
    }

    // Udskriver en centreret sektionsoverskrift omgivet af dobbeltlinjer
    private void printHeader(String title) {
        int padding = Math.max(0, (LINE_WIDTH - title.length()) / 2);
        System.out.println("\n" + DOUBLE_LINE);
        System.out.println(" ".repeat(padding) + title);
        System.out.println(DOUBLE_LINE);
    }

    // Viser en prompt og returnerer brugerens trimmede inputlinje
    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }
}
