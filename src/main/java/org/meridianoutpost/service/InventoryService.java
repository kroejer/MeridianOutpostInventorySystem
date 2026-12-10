package org.meridianoutpost.service;

import org.meridianoutpost.model.Inventory;
import org.meridianoutpost.model.InventorySlot;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.repository.InventoryRepository;

import java.sql.SQLException;
import java.util.List;

public class InventoryService {
    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    public List<Item> findAllItems() throws SQLException {
        return repository.findAllItems();
    }

    public Inventory findInventoryById(int id) throws SQLException {
        return repository.findInventoryById(id);
    }

    public void addItemToInventory(Inventory inventory, int itemId, int quantity) throws SQLException {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory blev ikke fundet.");
        }

        Item item = repository.findItemById(itemId);
        if (item == null) {
            throw new SQLException("Item not found.");
        }

        int slotNumber = inventory.findLowestAvailableSlotNumber();
        InventorySlot slot = new InventorySlot(item, quantity, slotNumber, false);
        inventory.validateSlot(slot);

        double updatedWeight = inventory.getCurrentWeight() + slot.getTotalSlotWeight();
        repository.addItemToInventory(inventory.getId(), itemId, quantity, slotNumber, updatedWeight);
        inventory.addSlot(slot);
    }

    public int removeItemFromInventory(int id) throws SQLException {
        if (repository.findItemById(id) != null) {
            int rowsAffected = repository.removeItemFromInventory(id);
            return rowsAffected;
        } else {
            throw new SQLException("Item not found.");
        }
    }

}
