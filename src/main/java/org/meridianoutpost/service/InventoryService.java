package org.meridianoutpost.service;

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


}
