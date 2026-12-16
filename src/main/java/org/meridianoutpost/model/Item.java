package org.meridianoutpost.model;

// Abstrakt superklasse for alle items i systemet med fælles egenskaber og standardadfærd.
public abstract class Item {
    private final Integer id;
    private String name;
    private String description;
    private Double value;
    private Double weight;
    private ItemType itemType;
    private int maxStackable;

    // Fuld konstruktør der validerer, at maxStackable er mindst 1
    public Item(Integer id, String name, String description, Double value, Double weight, ItemType itemType, int maxStackable) {
        if (maxStackable <= 0) {
            throw new IllegalArgumentException("Max stackable must be greater than 0.");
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

    // Returnerer true, hvis der kan ligge mere end ét af dette item i samme slot
    public boolean isStackable() {
        return maxStackable > 1;
    }

    // Overskrives af subklasser der holdes i hånden (f.eks. våben og værktøj)
    public HandType getHandType() {
        return null;
    }

    // Som standard kan et item udstyres, hvis det har en håndtype (overskrives f.eks. af kropsudstyr)
    public boolean isEquipable() {
        return getHandType() != null;
    }

    // Overskrives til true af udstyr der bæres på kroppen
    public boolean isBodyEquipment() {
        return false;
    }

    // Returnerer tekstlabel for den plads itemet udstyres på (Body eller håndtype)
    public String getEquipSlotLabel() {
        if (isBodyEquipment()) {
            return "Body";
        }
        return getHandType() != null ? getHandType().getDisplayName() : "";
    }

    // Overskrives af subklasser for at give en samlet visning af typespecifikke stats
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
            throw new IllegalArgumentException("Max stackable must be greater than 0.");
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
