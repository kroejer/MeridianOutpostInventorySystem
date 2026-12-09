package org.meridianoutpost.service;

import org.meridianoutpost.model.Inventory;
import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.repository.InventoryRepository;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InventoryService {
    private final InventoryRepository repository;
    private Inventory inventory;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.repository = inventoryRepository;
    }

    public void equipItem(int inventoryId, int slotNumber) throws SQLException {
        if (isNotEquipable(repository.readItemId(inventoryId, slotNumber))) {
            System.out.println("Item is not equipable.");
            return;
        }
        int itemId = repository.readItemId(inventoryId, slotNumber);
        int requiredHandType = readRequiredHandType(itemId);
        List<Integer> equipped = repository.checkIsEquipped(inventoryId);
        String itemName = repository.readItemName(itemId);
        if (equipped.contains(3)) {
            System.out.println("You are already equipped with a two-handed item.");
        } else if (requiredHandType == 1 && !equipped.contains(1)) {
            repository.equipItem(inventoryId, slotNumber, requiredHandType);
            System.out.println(itemName + " is now equipped in Main Hand");
        } else if (requiredHandType == 2 && !equipped.contains(2)) {
            repository.equipItem(inventoryId, slotNumber, requiredHandType);
            System.out.println(itemName + " is now equipped in Off Hand");
        } else if (requiredHandType == 3 && !equipped.contains(1) && !equipped.contains(2)) {
            repository.equipItem(inventoryId, slotNumber, requiredHandType);
            System.out.println(itemName + " is now equipped in Both Hands");
        } else {
            System.out.println("Unable to equip " + itemName);
        }
    }

    public boolean isNotEquipable(int itemId) throws SQLException {
        if (repository.readItemsHandType(itemId) == null) {
            return true;
        }
        return false;
    }

    public int readRequiredHandType(int itemId) throws SQLException {
        String handType = repository.readItemsHandType(itemId);
        if (handType == null) {
            return 0;
        }
        return switch (handType) {
            case "MAIN_HAND" -> 1;
            case "OFF_HAND" -> 2;
            case "TWO_HANDED" -> 3;
            default -> 0;
        };
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber) throws SQLException {
        repository.removeItemFromInventory(inventoryId, slotNumber);
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber, int removeAmount) throws SQLException {
        repository.remoteItemFromInventory(inventoryId, slotNumber, removeAmount);
    }

    public int getQuantityFromSlot(int inventoryId, int slotNumber) throws SQLException {
        return repository.getQuantityFromSlot(inventoryId, slotNumber);
    }

    public List<InventorySlot> showInventory(int inventoryId) throws SQLException {
        return repository.getInventory(inventoryId);
    }

    public List<Item> getAllItems() throws SQLException {
        return repository.getAllItems();
    }

    public Item getItemById(int id) throws SQLException {
        return repository.getItemById(id);
    }

    public boolean isStackable(int id) throws SQLException {
        if (repository.getItemStackSize(id) > 1) {
            return true;
        }
        return false;
    }

    public int readStackableAmount(int id) throws SQLException {
        return repository.getItemStackSize(id);
    }

    public void addItemToInventory(int inventoryId, Item item, int quantity) throws SQLException {
        double itemWeight = item.getWeight() * quantity;
        if (quantity > readStackableAmount(item.getId())) {
            throw new IllegalArgumentException("Quantity exceeds stackable limit for item: " + item.getName());
        } else if (itemWeight+readInventoryWeight(inventoryId)>60.00) {
            throw new IllegalArgumentException("Inventory weight exceeds max weight");
        } else if (readLowestAvailableSlotNumber(inventoryId)>readUnlockedSlots(inventoryId)) {
            throw new IllegalArgumentException("No unlocked slots available in inventory");
        }
        int slotNumber = readLowestAvailableSlotNumber(inventoryId);
        repository.addItemToInventory(inventoryId, item, quantity, slotNumber);
    }

    public int readUnlockedSlots(int inventoryId) throws SQLException {
        return repository.getUnlockedSlots(inventoryId);
    }

    public double readInventoryWeight(int inventoryId) throws SQLException {
        return repository.getInventoryWeight(inventoryId);
    }

    public int readLowestAvailableSlotNumber(int inventoryId) throws SQLException {
        Set<Integer> usedSlots = new HashSet<>(repository.getUsedSlotNumbers(inventoryId));
        int slotNumber = 1;
        while (usedSlots.contains(slotNumber)) {
            slotNumber++;
        }
        return slotNumber;
    }

    public void addAvailableSlots(int inventoryId, int additionalSlots) throws SQLException {
        if (additionalSlots <= 0) {
            throw new IllegalArgumentException("Additional slots must be greater than 0.");
        } else if (additionalSlots+readUnlockedSlots(inventoryId)>160) {
            throw new IllegalArgumentException("Inventory slots must not exceed 160.");
        }
        repository.addAvailableSlots(inventoryId, additionalSlots);
    }
}
