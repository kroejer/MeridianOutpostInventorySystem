package org.meridianoutpost.model;

// Repræsenterer energiceller og batterier med energikapacitet og celletype.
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

    // Formaterer energicellens type og kapacitet til visning i CLI
    @Override
    public String getStatsSummary() {
        String cellType = energyCellType != null ? energyCellType : "-";
        double capacity = energyCapacity != null ? energyCapacity : 0.0;
        return String.format("Cell Type: %s | Energy Capacity: %.2f", cellType, capacity);
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Energy Capacity: " + energyCapacity +
                ", Energy Cell Type: " + energyCellType;
    }
}
