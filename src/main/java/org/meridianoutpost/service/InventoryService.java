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

// Servicelag der koordinerer forretningslogik mellem CLI, modelklasser og database-repository.
public class InventoryService {
    private final InventoryRepository repository;
    // Indlæste items og inventories gemt i hukommelsen for hurtigt opslag via ID
    private final Map<Integer, Item> itemsById = new LinkedHashMap<>();
    private final Map<Integer, Inventory> inventories = new LinkedHashMap<>();

    public InventoryService(InventoryRepository inventoryRepository) {
        this.repository = inventoryRepository;
    }

    // Indlæser alle items og inventories fra databasen ind i hukommelsen
    public void loadData() throws SQLException {
        itemsById.clear();
        for (Item item : repository.loadAllItems()) {
            itemsById.put(item.getId(), item);
        }

        inventories.clear();
        inventories.putAll(repository.loadAllInventories(itemsById));
    }

    // Gemmer alle inventories i hukommelsen tilbage til databasen
    public void saveData() throws SQLException {
        repository.saveAllInventories(inventories.values());
    }

    // Finder et inventory ud fra ID eller kaster en fejl, hvis det ikke findes
    private Inventory getInventory(int inventoryId) {
        Inventory inventory = inventories.get(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory not found with ID: " + inventoryId);
        }
        return inventory;
    }

    // Returnerer en kopi af listen med alle tilgængelige items
    public List<Item> getAllItems() {
        return new ArrayList<>(itemsById.values());
    }

    // Finder et item ud fra ID eller kaster en fejl, hvis det ikke findes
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

    // Tilføjer et item til inventory i hukommelsen og gemmer det nye slot i databasen
    public void addItemToInventory(int inventoryId, Item item, int quantity) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot addedSlot = inventory.addItem(item, quantity);
        repository.insertSlot(inventoryId, addedSlot);
    }

    // Fjerner hele slottet fra inventory og sletter det i databasen
    public void removeItemFromInventory(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        inventory.removeItem(slotNumber);
        repository.deleteSlot(inventoryId, slotNumber);
    }

    // Fjerner et bestemt antal fra et slot; sletter slottet hvis det tømmes, ellers opdateres antallet
    public void removeItemFromInventory(int inventoryId, int slotNumber, int removeAmount) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        inventory.removeItem(slotNumber, removeAmount);
        InventorySlot remainingSlot = inventory.getSlotByNumber(slotNumber);
        if (remainingSlot == null) {
            repository.deleteSlot(inventoryId, slotNumber);
        } else {
            repository.updateSlotQuantity(inventoryId, slotNumber, remainingSlot.getQuantity());
        }
    }

    public int getQuantityFromSlot(int inventoryId, int slotNumber) {
        return getInventory(inventoryId).getQuantityFromSlot(slotNumber);
    }

    // Forsøger at udstyre et item og opdaterer kun databasen, hvis udstyrsstatus faktisk ændres
    public String equipItem(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot slot = inventory.getSlotByNumber(slotNumber);
        boolean wasEquipped = slot != null && slot.isEquipped();
        String result = inventory.equipItem(slotNumber);
        if (slot != null && slot.isEquipped() != wasEquipped) {
            repository.updateSlotEquipped(inventoryId, slot);
        }
        return result;
    }

    // Forsøger at afudstyre et item og opdaterer kun databasen, hvis udstyrsstatus faktisk ændres
    public String unequipItem(int inventoryId, int slotNumber) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        InventorySlot slot = inventory.getSlotByNumber(slotNumber);
        boolean wasEquipped = slot != null && slot.isEquipped();
        String result = inventory.unequipItem(slotNumber);
        if (slot != null && slot.isEquipped() != wasEquipped) {
            repository.updateSlotEquipped(inventoryId, slot);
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

    // Udvider antallet af oplåste slots i inventory og gemmer ændringen i databasen
    public void addAvailableSlots(int inventoryId, int additionalSlots) throws SQLException {
        Inventory inventory = getInventory(inventoryId);
        inventory.addAvailableSlots(additionalSlots);
        repository.updateUnlockedSlots(inventoryId, inventory.getUnlockedSlots());
    }
}
