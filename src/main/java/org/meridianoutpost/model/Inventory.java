package org.meridianoutpost.model;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private Double currentWeight;
    private final Double maxWeight;
    private int slotsUsed;
    private int maxSlots;
    private List<Item> items;

    public Inventory() throws IllegalArgumentException {
        this.currentWeight = 0.0;
        this.maxWeight = 60.0;
        this.slotsUsed = 0;
        this.maxSlots = 40;
        this.items = new ArrayList<>();
    }

    public List<Item> getItems() {
        return items;
    }

    public void addItem(Item item) throws IllegalArgumentException {
        if (slotsUsed >= maxSlots) {
            System.out.println("Cannot add item: Inventory is full.");
        } else {
            items.add(item);
            slotsUsed++;
            System.out.println("Item added to inventory: " + item.getName());
        }

    }

    public void removeItem(int id) throws IllegalArgumentException {
        Item itemToRemove = null;
        for (Item item : items) {
            if (item.getId() == id) {
                itemToRemove = item;
                break;
            }
        }
        if (itemToRemove != null) {
            items.remove(itemToRemove);
            slotsUsed--;
            System.out.println("Item removed from inventory: " + itemToRemove.getName());
        } else {
            System.out.println("Item not found in inventory.");
        }
    }
}
