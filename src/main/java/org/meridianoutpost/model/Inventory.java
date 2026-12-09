package org.meridianoutpost.model;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private final Integer id;
    private Double currentWeight;
    private Double maxWeight;
    private int unlockedSlots;
    private final List<InventorySlot> slots;

    public Inventory(Integer id, Double currentWeight, Double maxWeight, int maxSlots, List<InventorySlot> slots) {
        if (currentWeight == null || currentWeight < 0) {
            throw new IllegalArgumentException("Nuværende vægt skal være en positiv værdi.");
        }
        if (maxWeight == null || maxWeight <= 0) {
            throw new IllegalArgumentException("Max vægt skal være større end 0.");
        }
        if (maxSlots <= 0) {
            throw new IllegalArgumentException("Max slots skal være større end 0.");
        }
        this.id = id;
        this.currentWeight = currentWeight;
        this.maxWeight = maxWeight;
        this.unlockedSlots = maxSlots;
        this.slots = slots != null ? new ArrayList<>(slots) : new ArrayList<>();
    }

    public Integer getId() {
        return id;
    }

    public Double getCurrentWeight() {
        return currentWeight;
    }

    public Double getMaxWeight() {
        return maxWeight;
    }

    public int getUnlockedSlots() {
        return unlockedSlots;
    }

    public List<InventorySlot> getSlots() {
        return slots;
    }

    public void setUnlockedSlots(int unlockedSlots) {
        if (unlockedSlots < 40 || unlockedSlots > 160) {
            throw new IllegalArgumentException("Max slots skal være mellem 40 og 160.");
        }
        this.unlockedSlots = unlockedSlots;
    }

    public int getUsedSlots() {
        return slots.size();
    }

    public void addSlot(InventorySlot slot) {
        if (slot == null) {
            throw new IllegalArgumentException("Slot må ikke være null.");
        }
        if (getUsedSlots() >= unlockedSlots) {
            throw new IllegalArgumentException("Din inventory er fuld (max " + unlockedSlots + " slots).");
        }
        if (currentWeight + slot.getTotalSlotWeight() > maxWeight) {
            throw new IllegalArgumentException("Din inventory må ikke veje over " + maxWeight + " kg!");
        }
        slots.add(slot);
    }

    public boolean removeSlot(InventorySlot slot) {
        return slots.remove(slot);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Slots: %d/%d | Weight: %.2f/%.2f kg",
                id, getUsedSlots(), unlockedSlots, currentWeight, maxWeight);
    }
}
