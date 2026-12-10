package org.meridianoutpost.service;

import org.meridianoutpost.model.Inventory;
import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.repository.InventoryRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InventoryService {
    private final InventoryRepository repository;
    private final Map<Integer, Item> itemsById = new LinkedHashMap<>();
    private final Map<Integer, Inventory> inventories = new LinkedHashMap<>();

    public InventoryService(InventoryRepository inventoryRepository) {
        this.repository = inventoryRepository;
    }

    public void loadData() throws SQLException {
        itemsById.clear();
        for (Item item : repository.loadAllItems()) {
            itemsById.put(item.getId(), item);
        }

        inventories.clear();
        inventories.putAll(repository.loadAllInventories(itemsById));
    }

    public void saveData() throws SQLException {
        repository.saveAllInventories(inventories.values());
    }

    private Inventory getInventory(int inventoryId) {
        Inventory inventory = inventories.get(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory not found with ID: " + inventoryId);
        }
        return inventory;
    }

    public List<Integer> getInventoryIds() {
        return new ArrayList<>(inventories.keySet());
    }

    public List<Item> getAllItems() {
        return new ArrayList<>(itemsById.values());
    }

    public Item getItemById(int id) {
        Item item = itemsById.get(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found with ID: " + id);
        }
        return item;
    }

    public boolean isStackable(int itemId) {
        return getItemById(itemId).isStackable();
    }

    public int readStackableAmount(int itemId) {
        return getItemById(itemId).getMaxStackable();
    }

    public List<InventorySlot> showInventory(int inventoryId) {
        return getInventory(inventoryId).getSlots();
    }

    public List<InventorySlot> showEquippedItems(int inventoryId) {
        return getInventory(inventoryId).getEquippedSlots();
    }

    public void addItemToInventory(int inventoryId, Item item, int quantity) {
        getInventory(inventoryId).addItem(item, quantity);
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber) {
        getInventory(inventoryId).removeItem(slotNumber);
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber, int removeAmount) {
        getInventory(inventoryId).removeItem(slotNumber, removeAmount);
    }

    public int getQuantityFromSlot(int inventoryId, int slotNumber) {
        return getInventory(inventoryId).getQuantityFromSlot(slotNumber);
    }

    public String equipItem(int inventoryId, int slotNumber) {
        return getInventory(inventoryId).equipItem(slotNumber);
    }

    public String unequipItem(int inventoryId, int slotNumber) {
        return getInventory(inventoryId).unequipItem(slotNumber);
    }

    public int readUnlockedSlots(int inventoryId) {
        return getInventory(inventoryId).getUnlockedSlots();
    }

    public double readInventoryWeight(int inventoryId) {
        return getInventory(inventoryId).getCurrentWeight();
    }

    public double readInventoryMaxWeight(int inventoryId) {
        return getInventory(inventoryId).getMaxWeight();
    }

    public int readLowestAvailableSlotNumber(int inventoryId) {
        return getInventory(inventoryId).findLowestAvailableSlotNumber();
    }

    public void addAvailableSlots(int inventoryId, int additionalSlots) {
        getInventory(inventoryId).addAvailableSlots(additionalSlots);
    }
}
