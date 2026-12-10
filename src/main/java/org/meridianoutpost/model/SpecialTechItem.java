package org.meridianoutpost.model;

public class SpecialTechItem extends Item {
    private final TechnologyTier techTier;
    private Integer researchPointsRequired;

    public SpecialTechItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType,
                           int maxStackable, TechnologyTier tier, Integer researchPointsRequired) {
        super(id, name, description, value, weight, itemType, maxStackable);
        this.techTier = tier;
        this.researchPointsRequired = researchPointsRequired;
    }

    public TechnologyTier getTechTier() {
        return techTier;
    }

    public Integer getResearchPointsRequired() {
        return researchPointsRequired;
    }

    public void setResearchPointsRequired(Integer researchPointsRequired) {
        this.researchPointsRequired = researchPointsRequired;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Technology Tier: " + techTier +
                ", Research Points Required: " + researchPointsRequired;
    }
}
