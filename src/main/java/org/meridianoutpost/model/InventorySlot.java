package org.meridianoutpost.model;

import java.sql.SQLException;

public class InventorySlot {
    private Item item;
    private int maxQuantity;

    public InventorySlot(Item item) throws IllegalArgumentException {
        this.item = item;
        if (item instanceof ToolItem || item instanceof ProtectiveEquipmentItem || item instanceof SpecialTechItem || item instanceof WeaponItem) {
            this.maxQuantity = 1;
        } else if (item instanceof EnergyCellsItem) {
            this.maxQuantity = 20;
        } else if (item instanceof MedicalItem) {
            this.maxQuantity = 5;
        } else {
            throw new IllegalArgumentException("Invalid item type");
        }
    }

    public Item getItem() {
        return item;
    }

    public int getMaxQuantity() {
        return maxQuantity;
    }
}
