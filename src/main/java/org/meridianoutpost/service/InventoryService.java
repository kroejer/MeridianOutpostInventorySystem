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

    private Inventory getInventory(int inventoryId) {
        Inventory inventory = inventories.get(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory not found with ID: " + inventoryId);
        }
        return inventory;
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

    public void addItemToInventory(int inventoryId, Item item, int quantity) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        int slotNumber = inventory.findLowestAvailableSlotNumber();
        InventorySlot slot = new InventorySlot(item, quantity, slotNumber, false);
        inventory.validateSlot(slot);
        repository.insertInventorySlot(inventoryId, slot);
        inventory.addSlot(slot);
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber) throws SQLException {
        removeItemFromInventory(inventoryId, slotNumber, 1, true);
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber, int removeAmount) throws SQLException {
        removeItemFromInventory(inventoryId, slotNumber, removeAmount, false);
    }

    private void removeItemFromInventory(int inventoryId, int slotNumber, int removeAmount,
                                         boolean removeWholeSlot) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot slot = inventory.validateRemoveItem(slotNumber, removeAmount);
        boolean deleteSlot = removeWholeSlot || removeAmount == slot.getQuantity();
        if (deleteSlot) {
            repository.deleteInventorySlot(inventoryId, slotNumber);
        } else {
            repository.updateInventorySlotQuantity(inventoryId, slotNumber, slot.getQuantity() - removeAmount);
        }
        if (deleteSlot) {
            inventory.removeItem(slotNumber);
        } else {
            inventory.removeItem(slotNumber, removeAmount);
        }
    }

    public int getQuantityFromSlot(int inventoryId, int slotNumber) {
        return getInventory(inventoryId).getQuantityFromSlot(slotNumber);
    }

    public String equipItem(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot slot = inventory.getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        boolean wasEquipped = slot.isEquipped();
        String result = inventory.equipItem(slotNumber);
        if (wasEquipped || !slot.isEquipped()) {
            return result;
        }
        try {
            repository.updateInventorySlotEquipped(inventoryId, slotNumber, true);
        } catch (SQLException e) {
            slot.setEquipped(false);
            throw e;
        }
        return result;
    }

    public String unequipItem(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot slot = inventory.getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        boolean wasEquipped = slot.isEquipped();
        String result = inventory.unequipItem(slotNumber);
        if (!wasEquipped || slot.isEquipped()) {
            return result;
        }
        try {
            repository.updateInventorySlotEquipped(inventoryId, slotNumber, false);
        } catch (SQLException e) {
            slot.setEquipped(true);
            throw e;
        }
        return result;
    }

    public int readUnlockedSlots(int inventoryId) {
        return getInventory(inventoryId).getUnlockedSlots();
    }

    public double readInventoryWeight(int inventoryId) {
        return getInventory(inventoryId).getCurrentWeight();
    }

    public double readMaxInventoryWeight(int inventoryId) {
        return getInventory(inventoryId).getMaxWeight();
    }

    public int readLowestAvailableSlotNumber(int inventoryId) {
        return getInventory(inventoryId).findLowestAvailableSlotNumber();
    }

    public void addAvailableSlots(int inventoryId, int additionalSlots) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        int updatedSlotCount = inventory.getUnlockedSlotsAfterIncrease(additionalSlots);
        repository.updateUnlockedSlots(inventoryId, inventory.getUnlockedSlots(), updatedSlotCount);
        inventory.addAvailableSlots(additionalSlots);
    }
}
