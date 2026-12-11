package org.meridianoutpost.model;

public class ProtectiveEquipmentItem extends Item {
    private Integer defense;
    private Integer heatResistance;
    private Integer coldResistance;
    private Double oxygenTankCapacity;
    private final TechnologyTier techTier;

    public ProtectiveEquipmentItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType,
                                   int maxStackable, Integer defense, Integer heatResistance, Integer coldResistance,
                                   Double oxygenTankCapacity, TechnologyTier techTier) {
        super(id, name, description, value, weight, itemType, maxStackable);
        this.defense = defense;
        this.heatResistance = heatResistance;
        this.coldResistance = coldResistance;
        this.oxygenTankCapacity = oxygenTankCapacity;
        this.techTier = techTier;
    }

    @Override
    public boolean isEquipable() {
        return true;
    }

    public Integer getDefense() {
        return defense;
    }

    public Integer getHeatResistance() {
        return heatResistance;
    }

    public Integer getColdResistance() {
        return coldResistance;
    }

    public Double getOxygenTankCapacity() {
        return oxygenTankCapacity;
    }

    public TechnologyTier getTechTier() {
        return techTier;
    }

    public void setDefense(Integer defense) {
        this.defense = defense;
    }

    public void setHeatResistance(Integer heatResistance) {
        this.heatResistance = heatResistance;
    }

    public void setColdResistance(Integer coldResistance) {
        this.coldResistance = coldResistance;
    }

    public void setOxygenTankCapacity(Double oxygenTankCapacity) {
        this.oxygenTankCapacity = oxygenTankCapacity;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Defense: " + defense +
                ", Heat Resistance: " + heatResistance +
                ", Cold Resistance: " + coldResistance +
                ", Oxygen Tank Capacity: " + oxygenTankCapacity +
                ", Technology Tier: " + techTier;
    }
}
