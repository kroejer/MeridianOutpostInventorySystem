package org.meridianoutpost.model;

// Repræsenterer én plads (slot) i et inventory med tilhørende item, antal og udstyrsstatus.
public class InventorySlot {
    private Item item;
    private int quantity;
    private Integer slotNumber;
    private boolean equipped;

    // Opretter et slot og sikrer, at item ikke er null og antallet er positivt
    public InventorySlot(Item item, int quantity, Integer slotNumber, boolean equipped) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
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

    public void setItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null.");
        }
        this.item = item;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        this.quantity = quantity;
    }

    public void setSlotNumber(Integer slotNumber) {
        this.slotNumber = slotNumber;
    }

    public void setEquipped(boolean equipped) {
        this.equipped = equipped;
    }

    // Beregner slottets samlede vægt (stykvægt ganget med antal)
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