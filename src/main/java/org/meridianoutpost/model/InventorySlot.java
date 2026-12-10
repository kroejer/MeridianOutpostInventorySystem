package org.meridianoutpost.model;

public class InventorySlot {
    private Item item;
    private int quantity;
    private Integer slotNumber;
    private boolean equipped;

    public InventorySlot(Item item, int quantity, Integer slotNumber, boolean equipped) {
        if (item == null) {
            throw new IllegalArgumentException("Item må ikke være null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity skal være større end 0.");
        }
        if (quantity > item.getMaxStackable()) {
            throw new IllegalArgumentException("Du kan højst tilføje " + item.getMaxStackable()
                    + " af " + item.getName() + " i ét slot.");
        }
        this.item = item;
        this.quantity = quantity;
        this.slotNumber = slotNumber;
        this.equipped = equipped;
    }

    public Item getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public Integer getSlotNumber() {
        return slotNumber;
    }

    public boolean isEquipped() {
        return equipped;
    }

    public boolean isEquipable() {
        return item.isEquipable();
    }

    public void setItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item må ikke være null.");
        }
        if (quantity > item.getMaxStackable()) {
            throw new IllegalArgumentException("Du kan højst tilføje " + item.getMaxStackable()
                    + " af " + item.getName() + " i ét slot.");
        }
        this.item = item;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity skal være større end 0.");
        }
        if (quantity > item.getMaxStackable()) {
            throw new IllegalArgumentException("Du kan højst tilføje " + item.getMaxStackable()
                    + " af " + item.getName() + " i ét slot.");
        }
        this.quantity = quantity;
    }

    public void setSlotNumber(Integer slotNumber) {
        this.slotNumber = slotNumber;
    }

    public void setEquipped(boolean equipped) {
        this.equipped = equipped;
    }

    public double getTotalSlotWeight() {
        return item.getWeight() == null ? 0.0 : item.getWeight() * quantity;
    }

    @Override
    public String toString() {
        String slotText = slotNumber != null ? "Slot " + slotNumber + ": " : "";
        String equippedText = equipped ? " [Equipped]" : "";
        return slotText + item.getName() + " x" + quantity + equippedText
                + " | Weight: " + String.format("%.2f", getTotalSlotWeight()) + " kg";
    }
}