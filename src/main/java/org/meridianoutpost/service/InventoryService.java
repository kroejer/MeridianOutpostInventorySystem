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

    @FunctionalInterface
    private interface SqlAction {
        void execute() throws SQLException;
    }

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

    private void persistOrReload(SqlAction action) throws SQLException {
        try {
            action.execute();
        } catch (SQLException e) {
            try {
                loadData();
            } catch (SQLException reloadException) {
                e.addSuppressed(reloadException);
            }
            throw e;
        }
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

    public List<InventorySlot> showEquipableItems(int inventoryId) {
        return getInventory(inventoryId).getEquipableSlots();
    }

    public void addItemToInventory(int inventoryId, Item item, int quantity) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot addedSlot = inventory.addItem(item, quantity);
        persistOrReload(() -> repository.insertSlot(inventoryId, addedSlot));
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        inventory.removeItem(slotNumber);
        persistOrReload(() -> repository.deleteSlot(inventoryId, slotNumber));
    }

    public void removeItemFromInventory(int inventoryId, int slotNumber, int removeAmount) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        inventory.removeItem(slotNumber, removeAmount);
        InventorySlot remainingSlot = inventory.getSlotByNumber(slotNumber);
        if (remainingSlot == null) {
            persistOrReload(() -> repository.deleteSlot(inventoryId, slotNumber));
        } else {
            int newQuantity = remainingSlot.getQuantity();
            persistOrReload(() -> repository.updateSlotQuantity(inventoryId, slotNumber, newQuantity));
        }
    }

    public int getQuantityFromSlot(int inventoryId, int slotNumber) {
        return getInventory(inventoryId).getQuantityFromSlot(slotNumber);
    }

    public String equipItem(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot slot = inventory.getSlotByNumber(slotNumber);
        boolean wasEquipped = slot != null && slot.isEquipped();
        String result = inventory.equipItem(slotNumber);
        if (slot != null && slot.isEquipped() != wasEquipped) {
            persistOrReload(() -> repository.updateSlotEquipped(inventoryId, slot));
        }
        return result;
    }

    public String unequipItem(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot slot = inventory.getSlotByNumber(slotNumber);
        boolean wasEquipped = slot != null && slot.isEquipped();
        String result = inventory.unequipItem(slotNumber);
        if (slot != null && slot.isEquipped() != wasEquipped) {
            persistOrReload(() -> repository.updateSlotEquipped(inventoryId, slot));
        }
        return result;
    }

    public int readUnlockedSlots(int inventoryId) {
        return getInventory(inventoryId).getUnlockedSlots();
    }

    public double readInventoryWeight(int inventoryId) {
        return getInventory(inventoryId).getCurrentWeight();
    }

    public double readMaxWeight(int inventoryId) {
        return getInventory(inventoryId).getMaxWeight();
    }

    public int readLowestAvailableSlotNumber(int inventoryId) {
        return getInventory(inventoryId).findLowestAvailableSlotNumber();
    }

    public void addAvailableSlots(int inventoryId, int additionalSlots) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        inventory.addAvailableSlots(additionalSlots);
        int updatedUnlockedSlots = inventory.getUnlockedSlots();
        persistOrReload(() -> repository.updateUnlockedSlots(inventoryId, updatedUnlockedSlots));
    }
}
