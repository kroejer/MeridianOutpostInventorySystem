package org.meridianoutpost.service;

import org.meridianoutpost.model.Item;
import org.meridianoutpost.repository.InventoryRepository;

import java.sql.SQLException;
import java.util.List;

public class InventoryService {
    private final InventoryRepository repository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.repository = inventoryRepository;
    }

    public void addItem(String name, String description, Double value, Double weight, String itemType) throws SQLException {
        repository.addItem(name, description, value, weight, itemType);
    }

    public List<Item> getAllItems() throws SQLException {
        return repository.getAllItems();
    }
}
