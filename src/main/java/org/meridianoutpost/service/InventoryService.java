package org.meridianoutpost.service;

import org.meridianoutpost.model.Inventory;
import org.meridianoutpost.model.Item;
import org.meridianoutpost.model.ItemType;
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

    public Item addItemToInventory(int id) throws SQLException {
        if (repository.findItemById(id) != null) {
            return repository.findItemById(id);
        }
        throw new SQLException("Item not found.");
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
