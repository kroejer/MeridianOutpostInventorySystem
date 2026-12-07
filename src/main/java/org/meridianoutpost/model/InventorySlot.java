package org.meridianoutpost.model;

public class InventorySlot {
    private final Integer id;
    private final Integer inventoryId;
    private Item item;
    private int quantity;
    private Integer slotNumber;
    private boolean equipped;

    public InventorySlot(Integer id, Integer inventoryId, Item item, int quantity, Integer slotNumber, boolean equipped) {
        if (item == null) {
            throw new IllegalArgumentException("Item må ikke være null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity skal være større end 0.");
        }
        this.id = id;
        this.inventoryId = inventoryId;
        this.item = item;
        this.quantity = quantity;
        this.slotNumber = slotNumber;
        this.equipped = equipped;
    }

    public InventorySlot(Integer inventoryId, Item item, int quantity, Integer slotNumber, boolean equipped) {
        this(null, inventoryId, item, quantity, slotNumber, equipped);
    }

    public InventorySlot(Integer inventoryId, Item item, Integer slotNumber) {
        this(null, inventoryId, item, 1, slotNumber, false);
    }

    public Integer getId() {
        return id;
    }

    public Integer getInventoryId() {
        return inventoryId;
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
            throw new IllegalArgumentException("Item må ikke være null.");
        }
        this.item = item;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity skal være større end 0.");
        }
        this.quantity = quantity;
    }

    public void setSlotNumber(Integer slotNumber) {
        this.slotNumber = slotNumber;
    }

    public void setEquipped(boolean equipped) {
        this.equipped = equipped;
    }

    public double getTotalWeight() {
        return item.getWeight() == null ? 0.0 : item.getWeight() * quantity;
    }

    @Override
    public String toString() {
        String slotText = slotNumber != null ? "Slot " + slotNumber + ": " : "";
        String equippedText = equipped ? " [Equipped]" : "";
        return slotText + item.getName() + " x" + quantity + equippedText
                + " | Weight: " + String.format("%.2f", getTotalWeight()) + " kg";
    }
}
