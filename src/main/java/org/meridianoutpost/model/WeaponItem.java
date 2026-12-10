package org.meridianoutpost.model;

public class WeaponItem extends Item {
    private final HandType handType;
    private final TechnologyTier techTier;
    private Integer damage;
    private Integer energyCellsCapacity;

    public WeaponItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType,
                      int maxStackable, HandType handType, TechnologyTier techTier, Integer damage, Integer energyCellsCapacity) {
        super(id, name, description, value, weight, itemType, maxStackable);
        this.handType = handType;
        this.techTier = techTier;
        this.damage = damage;
        this.energyCellsCapacity = energyCellsCapacity;
    }

    @Override
    public HandType getHandType() {
        return handType;
    }

    public TechnologyTier getTechTier() {
        return techTier;
    }

    public Integer getDamage() {
        return damage;
    }

    public Integer getEnergyCellsCapacity() {
        return energyCellsCapacity;
    }

    public void setDamage(Integer damage) {
        this.damage = damage;
    }

    public void setEnergyCellsCapacity(Integer energyCellsCapacity) {
        this.energyCellsCapacity = energyCellsCapacity;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Hand Type: " + handType +
                ", Technology Tier: " + techTier +
                ", Damage: " + damage +
                ", Energy Cells Capacity: " + energyCellsCapacity;
    }
}
