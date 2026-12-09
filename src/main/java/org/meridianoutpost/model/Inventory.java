package org.meridianoutpost.model;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    public static final double DEFAULT_MAX_WEIGHT = 60.00;
    public static final int DEFAULT_MAX_SLOTS = 40;

    private final Integer id;
    private String name;
    private Double maxWeight;
    private int maxSlots;
    private final List<InventoryItem> slots;

    public Inventory(Integer id, String name, Double maxWeight, int maxSlots, List<InventoryItem> slots) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Inventory-navn skal udfyldes.");
        }
        if (maxWeight == null || maxWeight <= 0) {
            throw new IllegalArgumentException("Max vægt skal være større end 0.");
        }
        if (maxSlots <= 0) {
            throw new IllegalArgumentException("Max slots skal være større end 0.");
        }

        this.id = id;
        this.name = name;
        this.maxWeight = maxWeight;
        this.maxSlots = maxSlots;
        this.slots = slots != null ? new ArrayList<>(slots) : new ArrayList<>();
    }

    public Inventory(Integer id, String name, Double maxWeight, int maxSlots) {
        this(id, name, maxWeight, maxSlots, new ArrayList<>());
    }

    public Inventory(String name) {
        this(null, name, DEFAULT_MAX_WEIGHT, DEFAULT_MAX_SLOTS, new ArrayList<>());
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public List<InventoryItem> getSlots() {
        return slots;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Inventory-navn skal udfyldes.");
        }
        this.name = name;
    }

    public void setMaxWeight(Double maxWeight) {
        if (maxWeight == null || maxWeight <= 0) {
            throw new IllegalArgumentException("Max vægt skal være større end 0.");
        }
        this.maxWeight = maxWeight;
    }

    public void setMaxSlots(int maxSlots) {
        if (maxSlots <= 0) {
            throw new IllegalArgumentException("Max slots skal være større end 0.");
        }
        this.maxSlots = maxSlots;
    }

    public double getCurrentWeight() {
        double totalWeight = 0.0;
        for (InventoryItem slot : slots) {
            totalWeight += slot.getTotalWeight();
        }
        return totalWeight;
    }

    public int getUsedSlots() {
        return slots.size();
    }

    public void addSlot(InventoryItem slot) {
        if (slot == null) {
            throw new IllegalArgumentException("Slot må ikke være null.");
        }
        if (getUsedSlots() >= maxSlots) {
            throw new IllegalArgumentException("Din inventory er fuld (max " + maxSlots + " slots).");
        }
        if (getCurrentWeight() + slot.getTotalWeight() > maxWeight) {
            throw new IllegalArgumentException("Din inventory må ikke veje over " + maxWeight + " kg!");
        }
        slots.add(slot);
    }

    public boolean removeSlot(InventoryItem slot) {
        return slots.remove(slot);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Slots: %d/%d | Weight: %.2f/%.2f kg",
                id, name, getUsedSlots(), maxSlots, getCurrentWeight(), maxWeight);
    }
}
