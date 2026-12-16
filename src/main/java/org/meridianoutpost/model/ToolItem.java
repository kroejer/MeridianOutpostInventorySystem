package org.meridianoutpost.model;

// Repræsenterer håndholdt værktøj med holdbarhed, håndtype og teknologiniveau.
public class ToolItem extends Item {
    private int durability;
    private HandType handType;
    private final TechnologyTier technologyTier;

    public ToolItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType,
                    int maxStackable, Integer durability, HandType handType, TechnologyTier tier) {
        super(id, name, description, value, weight, itemType, maxStackable);
        this.durability = durability;
        this.handType = handType;
        this.technologyTier = tier;
    }

    public int getDurability() {
        return durability;
    }

    @Override
    public HandType getHandType() {
        return handType;
    }

    public TechnologyTier getTechnologyTier() {
        return technologyTier;
    }

    public void setDurability(int durability) {
        this.durability = durability;
    }

    public void setHandType(HandType handType) {
        this.handType = handType;
    }

    // Formaterer håndtype, teknologiniveau og holdbarhed til visning i CLI
    @Override
    public String getStatsSummary() {
        String hand = handType != null ? handType.getDisplayName() : "-";
        String tier = technologyTier != null ? technologyTier.getDisplayName() : "-";
        return String.format("Hand: %s | Tier: %s | Durability: %d", hand, tier, durability);
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Durability: " + durability +
                ", Hand Type: " + handType +
                ", Technology Tier: " + technologyTier;
    }
}
