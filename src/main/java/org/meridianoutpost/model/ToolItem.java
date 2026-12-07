package org.meridianoutpost.model;

public class ToolItem extends Item {
    private int durability;
    private HandType handType;
    private final TechnologyTier tier;


    public ToolItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType, Integer durability, HandType handType, TechnologyTier tier) {
        super(id, name, description, value, weight, itemType);
        this.durability = durability;
        this.handType = handType;
        this.tier = tier;
    }

    public int getDurability() {
        return durability;
    }

    public HandType getHandType() {
        return handType;
    }

    public TechnologyTier getTier() {
        return tier;
    }

    public void setDurability(int durability) {
        this.durability = durability;
    }

    public void setHandType(HandType handType) {
        this.handType = handType;
    }

    @Override
    public String toString() {
        return super.toString() + " | Durability: " + durability + " | Hand: " + handType + " | Tier: " + tier;
    }
}
