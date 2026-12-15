package org.meridianoutpost.model;

public abstract class Item {
    private final Integer id;
    private String name;
    private String description;
    private Double value;
    private Double weight;
    private ItemType itemType;
    private int maxStackable;

    public Item(Integer id, String name, String description, Double value, Double weight, ItemType itemType, int maxStackable) {
        if (maxStackable <= 0) {
            throw new IllegalArgumentException("Max stackable skal være større end 0.");
        }
        this.id = id;
        this.name = name;
        this.description = description;
        this.value = value;
        this.weight = weight;
        this.itemType = itemType;
        this.maxStackable = maxStackable;
    }

    public Item(Integer id, String name, String description, Double value, Double weight, ItemType itemType) {
        this(id, name, description, value, weight, itemType, 1);
    }

    public Item(String name, String description, Double value, Double weight, ItemType itemType) {
        this(null, name, description, value, weight, itemType, 1);
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Double getValue() {
        return value;
    }

    public Double getWeight() {
        return weight;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public int getMaxStackable() {
        return maxStackable;
    }

    public boolean isStackable() {
        return maxStackable > 1;
    }

    public HandType getHandType() {
        return null;
    }

    public boolean isEquipable() {
        return getHandType() != null;
    }

    public boolean isBodyEquipment() {
        return false;
    }

    public String getEquipSlotLabel() {
        if (isBodyEquipment()) {
            return "Body";
        }
        return getHandType() != null ? getHandType().getDisplayName() : "";
    }

    public String getStatsSummary() {
        return "";
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public void setItemType(ItemType itemType) {
        this.itemType = itemType;
    }

    public void setMaxStackable(int maxStackable) {
        if (maxStackable <= 0) {
            throw new IllegalArgumentException("Max stackable skal være større end 0.");
        }
        this.maxStackable = maxStackable;
    }

    @Override
    public String toString() {
        return "ID: " + id +
                ", Name: " + name +
                ", Description: " + description +
                ", Value: " + value +
                ", Weight: " + weight +
                ", Item Type: " + itemType;
    }
}
