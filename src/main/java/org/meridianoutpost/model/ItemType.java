package org.meridianoutpost.model;

public enum ItemType {
    TOOL("Tool"),
    PROTECTIVEEQUIPMENT("Protective Equipment"),
    ENERGYCELLS("Energy Cells"),
    MEDICALSUPPLIES("Medical Supplies"),
    SPECIALTECHNOLOGY("Special Technology"),
    WEAPON("Weapon");

    private final String displayName;

    ItemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
