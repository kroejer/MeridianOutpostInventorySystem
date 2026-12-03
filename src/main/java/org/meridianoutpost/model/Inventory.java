package org.meridianoutpost.model;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private Double weight;
    private int itemSlots;
    private List<Item> items;

    public Inventory(Double weight, int itemSlots) throws IllegalArgumentException {
        if (weight == null) {
            throw new IllegalArgumentException("Din inventory vægt skal initialiseres");
        } else if (weight > 60) {
            throw new IllegalArgumentException("Din inventory må ikke veje over 60 kilo!");
        } else if (weight < 0) {
            throw new IllegalArgumentException("Din inventory vægt må ikke være negativ");
        } else {
            this.weight = weight;
            this.itemSlots = itemSlots;
            this.items = new ArrayList<>();
        }
    }

    public Inventory(List<Item> items) {
        this.items = items;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public List<Item> getItems() {
        return items;
    }
}
