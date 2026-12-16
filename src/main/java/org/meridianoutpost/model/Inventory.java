package org.meridianoutpost.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Repræsenterer et inventory med regler for vægtgrænse, oplåste slots og udstyr.
public class Inventory {
    private static final int MIN_UNLOCKED_SLOTS = 40;
    private static final int MAX_UNLOCKED_SLOTS = 160;

    private final Integer id;
    private Double maxWeight;
    private int unlockedSlots;
    private final List<InventorySlot> slots;

    // Opretter et inventory, validerer vægt- og slot-grænser og sorterer eksisterende slots
    public Inventory(Integer id, Double maxWeight, int unlockedSlots, List<InventorySlot> slots) {
        if (maxWeight == null || maxWeight <= 0) {
            throw new IllegalArgumentException("Max weight must be greater than 0.");
        }
        if (unlockedSlots <= 0) {
            throw new IllegalArgumentException("Unlocked slots must be greater than 0.");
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

    // Beregner den samlede vægt af alle items i inventory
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

    // Returnerer alle slots, som i øjeblikket er udstyret
    public List<InventorySlot> getEquippedSlots() {
        return slots.stream()
                .filter(InventorySlot::isEquipped)
                .toList();
    }

    // Returnerer alle slots med items, der kan udstyres og endnu ikke er udstyret
    public List<InventorySlot> getEquipableSlots() {
        return slots.stream()
                .filter(slot -> slot.getItem().isEquipable() && !slot.isEquipped())
                .toList();
    }

    // Sætter antal oplåste slots inden for det tilladte interval (40-160)
    public void setUnlockedSlots(int unlockedSlots) {
        if (unlockedSlots < MIN_UNLOCKED_SLOTS || unlockedSlots > MAX_UNLOCKED_SLOTS) {
            throw new IllegalArgumentException("Unlocked slots must be between " + MIN_UNLOCKED_SLOTS + " and " + MAX_UNLOCKED_SLOTS + ".");
        }
        this.unlockedSlots = unlockedSlots;
    }

    // Låser ekstra slots op, så længe den øvre grænse (MAX_UNLOCKED_SLOTS) ikke overskrides
    public void addAvailableSlots(int additionalSlots) {
        if (additionalSlots <= 0) {
            throw new IllegalArgumentException("Additional slots must be greater than 0.");
        }
        if (unlockedSlots + additionalSlots > MAX_UNLOCKED_SLOTS) {
            throw new IllegalArgumentException("Inventory slots must not exceed " + MAX_UNLOCKED_SLOTS + ".");
        }
        this.unlockedSlots += additionalSlots;
    }

    public int getUsedSlots() {
        return slots.size();
    }

    // Finder det laveste ledige slotnummer fra 1 og opefter (genbruger huller efter fjernede items)
    public int findLowestAvailableSlotNumber() {
        Set<Integer> usedSlots = new HashSet<>();
        for (InventorySlot slot : slots) {
            if (slot.getSlotNumber() != null) {
                usedSlots.add(slot.getSlotNumber());
            }
        }

        int slotNumber = 1;
        while (usedSlots.contains(slotNumber)) {
            slotNumber++;
        }
        return slotNumber;
    }

    // Finder et slot ud fra slotnummer, eller returnerer null hvis slottet er tomt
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

    // Validerer antal, stack-grænse, vægt og ledige slots og placerer item i laveste ledige slot
    public InventorySlot addItem(Item item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null.");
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

    // Tilføjer et allerede oprettet slot, hvis der er plads og vægtkapacitet nok
    public void addSlot(InventorySlot slot) {
        if (slot == null) {
            throw new IllegalArgumentException("Slot must not be null.");
        }
        if (getUsedSlots() >= unlockedSlots) {
            throw new IllegalStateException("Your inventory is full (max " + unlockedSlots + " slots).");
        }
        if (getCurrentWeight() + slot.getTotalSlotWeight() > maxWeight) {
            throw new IllegalArgumentException("Your inventory weight must not exceed " + maxWeight + " kg.");
        }
        slots.add(slot);
        sortSlots();
    }

    public boolean removeSlot(InventorySlot slot) {
        return slots.remove(slot);
    }

    // Fjerner hele slottet på det angivne slotnummer
    public void removeItem(int slotNumber) {
        InventorySlot slot = getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        slots.remove(slot);
    }

    // Fjerner et bestemt antal fra et slot; fjerner hele slottet, hvis hele stakken tømmes
    public void removeItem(int slotNumber, int removeAmount) {
        InventorySlot slot = getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        if (removeAmount <= 0 || removeAmount > slot.getQuantity()) {
            throw new IllegalArgumentException("Remove amount must be between 1 and " + slot.getQuantity() + ".");
        }
        if (removeAmount == slot.getQuantity()) {
            slots.remove(slot);
        } else {
            slot.setQuantity(slot.getQuantity() - removeAmount);
        }
    }

    // Udstyrer et item ud fra reglerne for kropsudstyr samt main hand, off hand og two-handed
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

        // Der må kun være ét stykke beskyttelsesudstyr (kropsudstyr) udstyret ad gangen
        if (item.isBodyEquipment()) {
            for (InventorySlot existingSlot : slots) {
                if (existingSlot.isEquipped() && existingSlot.getItem().isBodyEquipment()) {
                    return "You are already wearing protective equipment (" + existingSlot.getItem().getName() + ").";
                }
            }
            slot.setEquipped(true);
            return item.getName() + " is now equipped on Body";
        }

        // Tjek hvilke håndpladser der allerede er optaget af udstyrede items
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

        // Et tohånds-item blokerer begge hænder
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

    // Afudstyrer itemet i det angivne slot, hvis det er udstyret
    public String unequipItem(int slotNumber) {
        InventorySlot slot = getSlotByNumber(slotNumber);
        if (slot == null) {
            throw new IllegalArgumentException("No item found in slot " + slotNumber + ".");
        }
        if (!slot.isEquipped()) {
            return slot.getItem().getName() + " is not currently equipped.";
        }
        slot.setEquipped(false);
        return slot.getItem().getName() + " has been unequipped.";
    }

    // Sorterer slots stigende efter slotnummer med null-værdier til sidst
    private void sortSlots() {
        slots.sort(Comparator.comparing(InventorySlot::getSlotNumber, Comparator.nullsLast(Integer::compareTo)));
    }

    @Override
    public String toString() {
        return String.format("[%s] Slots: %d/%d | Weight: %.2f/%.2f kg",
                id, getUsedSlots(), unlockedSlots, getCurrentWeight(), maxWeight);
    }
}
