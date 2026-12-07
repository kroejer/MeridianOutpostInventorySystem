package org.meridianoutpost.model;

import java.util.List;

public class Inventory {
    private Double maxWeight;
    private int slotsUnlocked;
    private InventorySlot[] inventorySlots;

    public Inventory(Double maxWeight, int slotsUnlocked, InventorySlot[] inventorySlots) throws IllegalArgumentException {
        this.maxWeight = maxWeight;
        this.slotsUnlocked = slotsUnlocked;
        this.inventorySlots = new InventorySlot[slotsUnlocked];

    }

}
