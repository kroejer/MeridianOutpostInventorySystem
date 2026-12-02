package org.meridianoutpost.model;

public class EnergyCellsItem extends Item {
    private Double capacity;
    private String energyCellType;

    public EnergyCellsItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType, Double capacity,
                           String energyCellType) {
        super(id, name, description, value, weight, itemType);
        this.capacity = capacity;
        this.energyCellType = energyCellType;
    }

    public Double getCapacity() {
        return capacity;
    }

    public String getEnergyCellType() {
        return energyCellType;
    }

    public void setCapacity(Double capacity) {
        this.capacity = capacity;
    }

    public void setEnergyCellType(String energyCellType) {
        this.energyCellType = energyCellType;
    }
}
