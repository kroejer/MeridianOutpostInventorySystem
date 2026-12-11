package org.meridianoutpost.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Inventory {
    private static final int MIN_UNLOCKED_SLOTS = 40;
    private static final int MAX_UNLOCKED_SLOTS = 160;

    private final Integer id;
    private Double maxWeight;
    private int unlockedSlots;
    private final List<InventorySlot> slots;

    public Inventory(Integer id, Double maxWeight, int unlockedSlots, List<InventorySlot> slots) {
        if (maxWeight == null || maxWeight <= 0) {
            throw new IllegalArgumentException("Max vægt skal være større end 0.");
        }
        if (unlockedSlots <= 0) {
            throw new IllegalArgumentException("Max slots skal være større end 0.");
        }
        this.id = id;
        this.maxWeight = maxWeight;
        this.unlockedSlots = unlockedSlots;
        this.slots = slots != null ? new ArrayList<>(slots) : new ArrayList<>();
        sortSlots();
    }

    public Integer getId() {
        return id;
    }

    public Double getCurrentWeight() {
        double totalWeight = 0.0;
        for (InventorySlot slot : slots) {
            totalWeight += slot.getTotalSlotWeight();
        }
        return totalWeight;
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

    public List<InventorySlot> getEquippedSlots() {
        return slots.stream()
                .filter(InventorySlot::isEquipped)
                .toList();
    }

    public void setUnlockedSlots(int unlockedSlots) {
        if (unlockedSlots < MIN_UNLOCKED_SLOTS || unlockedSlots > MAX_UNLOCKED_SLOTS) {
            throw new IllegalArgumentException("Max slots skal være mellem " + MIN_UNLOCKED_SLOTS + " og " + MAX_UNLOCKED_SLOTS + ".");
        }
        this.unlockedSlots = unlockedSlots;
    }

    public void addAvailableSlots(int additionalSlots) {
        unlockedSlots = getUnlockedSlotsAfterIncrease(additionalSlots);
    }

    public int getUnlockedSlotsAfterIncrease(int additionalSlots) {
        if (additionalSlots <= 0) {
            throw new IllegalArgumentException("Additional slots must be greater than 0.");
        }
        if (unlockedSlots + additionalSlots > MAX_UNLOCKED_SLOTS) {
            throw new IllegalArgumentException("Inventory slots must not exceed " + MAX_UNLOCKED_SLOTS + ".");
        }
        return unlockedSlots + additionalSlots;
    }

    public int getUsedSlots() {
        return slots.size();
    }

    public int findLowestAvailableSlotNumber() {
        Set<Integer> usedSlots = new HashSet<>();
        for (InventorySlot slot : slots) {
            if (slot.getSlotNumber() != null) {
                usedSlots.add(slot.getSlotNumber());
            }
        }

        for (int slotNumber = 1; slotNumber <= unlockedSlots; slotNumber++) {
            if (!usedSlots.contains(slotNumber)) {
                return slotNumber;
            }
        }
        throw new IllegalStateException("Ingen ledige slots i inventory.");
    }

    public InventorySlot getSlotByNumber(int slotNumber) {
        for (InventorySlot slot : slots) {
            if (Integer.valueOf(slotNumber).equals(slot.getSlotNumber())) {
                return slot;
            }
        }
        return null;
    }

    public int getQuantityFromSlot(int slotNumber) {
        InventorySlot slot = getSlotByNumber(slotNumber);
        return slot != null ? slot.getQuantity() : 0;
    }

    public InventorySlot addItem(Item item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Item må ikke være null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        if (quantity > item.getMaxStackable()) {
            throw new IllegalArgumentException("Quantity exceeds stackable limit for item: " + item.getName());
        }
        double itemWeight = (item.getWeight() == null ? 0.0 : item.getWeight()) * quantity;
        if (getCurrentWeight() + itemWeight > maxWeight) {
            throw new IllegalArgumentException("Inventory weight exceeds max weight");
        }
        int slotNumber = findLowestAvailableSlotNumber();
        if (slotNumber > unlockedSlots) {
            throw new IllegalStateException("No unlocked slots available in inventory");
        }
        InventorySlot newSlot = new InventorySlot(item, quantity, slotNumber, false);
        slots.add(newSlot);
        sortSlots();
        return newSlot;
    }

    public void addSlot(InventorySlot slot) {
        validateSlot(slot);
        slots.add(slot);
        sortSlots();
    }

    public void validateSlot(InventorySlot slot) {
        if (slot == null) {
            throw new IllegalArgumentException("Slot må ikke være null.");
        }
        if (getUsedSlots() >= unlockedSlots) {
            throw new IllegalStateException("Din inventory er fuld (max " + unlockedSlots + " slots).");
        }
        if (slot.getQuantity() > slot.getItem().getMaxStackable()) {
            throw new IllegalArgumentException("Quantity exceeds stackable limit for item: "
                    + slot.getItem().getName());
        }
        if (slot.getSlotNumber() != null
                && (slot.getSlotNumber() < 1 || slot.getSlotNumber() > unlockedSlots)) {
            throw new IllegalArgumentException("Slot number must be between 1 and " + unlockedSlots + ".");
        }
        if (slot.getSlotNumber() != null && getSlotByNumber(slot.getSlotNumber()) != null) {
            throw new IllegalArgumentException("Slot " + slot.getSlotNumber() + " is already occupied.");
        }
        if (getCurrentWeight() + slot.getTotalSlotWeight() > maxWeight) {
            throw new IllegalArgumentException("Din inventory må ikke veje over " + maxWeight + " kg!");
        }
    }

    public boolean removeSlot(InventorySlot slot) {
        return slots.remove(slot);
    }

    public void removeItem(int slotNumber) {
        InventorySlot slot = validateRemoveItem(slotNumber, getQuantityFromSlot(slotNumber));
        slots.remove(slot);
    }

    public void removeItem(int slotNumber, int removeAmount) {
        InventorySlot slot = validateRemoveItem(slotNumber, removeAmount);
        if (removeAmount == slot.getQuantity()) {
            slots.remove(slot);
        } else {
            slot.setQuantity(slot.getQuantity() - removeAmount);
        }
    }

    public InventorySlot validateRemoveItem(int slotNumber, int removeAmount) {
        InventorySlot slot = getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        if (removeAmount <= 0 || removeAmount > slot.getQuantity()) {
            throw new IllegalArgumentException("Remove amount must be between 1 and " + slot.getQuantity() + ".");
        }
        return slot;
    }

    public String equipItem(int slotNumber) {
        InventorySlot slot = getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        Item item = slot.getItem();
        if (!item.isEquipable()) {
            return "Item is not equipable.";
        }
        if (slot.isEquipped()) {
            return item.getName() + " is already equipped.";
        }
        if (item instanceof ProtectiveEquipmentItem) {
            slot.setEquipped(true);
            return item.getName() + " is now equipped.";
        }

        boolean mainHandOccupied = false;
        boolean offHandOccupied = false;
        boolean twoHandedOccupied = false;
        for (InventorySlot existingSlot : slots) {
            if (existingSlot.isEquipped() && existingSlot.getItem().getHandType() != null) {
                switch (existingSlot.getItem().getHandType()) {
                    case MAIN_HAND -> mainHandOccupied = true;
                    case OFF_HAND -> offHandOccupied = true;
                    case TWO_HANDED -> twoHandedOccupied = true;
                }
            }
        }

        if (twoHandedOccupied) {
            return "You are already equipped with a two-handed item.";
        }

        HandType requiredHandType = item.getHandType();
        if (requiredHandType == HandType.MAIN_HAND && !mainHandOccupied) {
            slot.setEquipped(true);
            return item.getName() + " is now equipped in Main Hand";
        } else if (requiredHandType == HandType.OFF_HAND && !offHandOccupied) {
            slot.setEquipped(true);
            return item.getName() + " is now equipped in Off Hand";
        } else if (requiredHandType == HandType.TWO_HANDED && !mainHandOccupied && !offHandOccupied) {
            slot.setEquipped(true);
            return item.getName() + " is now equipped in Both Hands";
        } else {
            return "Unable to equip " + item.getName();
        }
    }

    public String unequipItem(int slotNumber) {
        InventorySlot slot = getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        if (!slot.isEquipped()) {
            return slot.getItem().getName() + " is not currently equipped.";
        }
        slot.setEquipped(false);
        if (slot.getItem() instanceof ProtectiveEquipmentItem) {
            return "Protective equipment " + slot.getItem().getName() + " has been unequipped.";
        }
        return slot.getItem().getName() + " has been unequipped.";
    }

    private void sortSlots() {
        slots.sort(Comparator.comparing(InventorySlot::getSlotNumber, Comparator.nullsLast(Integer::compareTo)));
    }

    @Override
    public String toString() {
        return String.format("[%s] Slots: %d/%d | Weight: %.2f/%.2f kg",
                id, getUsedSlots(), unlockedSlots, getCurrentWeight(), maxWeight);
    }
}
