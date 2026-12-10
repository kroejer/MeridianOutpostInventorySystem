package org.meridianoutpost.model;

public class EnergyCellsItem extends Item {
    private Double energyCapacity;
    private String energyCellType;

    public EnergyCellsItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType,
                           int maxStackable, Double energyCapacity, String energyCellType) {
        super(id, name, description, value, weight, itemType, maxStackable);
        this.energyCapacity = energyCapacity;
        this.energyCellType = energyCellType;
    }

    public Double getEnergyCapacity() {
        return energyCapacity;
    }

    public String getEnergyCellType() {
        return energyCellType;
    }

    public void setEnergyCapacity(Double energyCapacity) {
        this.energyCapacity = energyCapacity;
    }

    public void setEnergyCellType(String energyCellType) {
        this.energyCellType = energyCellType;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Energy Capacity: " + energyCapacity +
                ", Energy Cell Type: " + energyCellType;
    }
}
