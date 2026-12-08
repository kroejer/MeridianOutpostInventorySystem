package org.meridianoutpost.service;

import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.repository.InventoryRepository;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InventoryService {
    private final InventoryRepository repository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.repository = inventoryRepository;
    }

    public List<Item> getAllItems() throws SQLException {
        return repository.getAllItems();
    }

    public Item getItemById(int id) throws SQLException {
        return repository.getItemById(id);
    }

    public List<InventorySlot> getInventorySlots(int inventoryId) throws SQLException {
        return repository.getInventorySlots(inventoryId);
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
