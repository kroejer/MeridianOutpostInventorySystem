package org.meridianoutpost.model;

// Angiver teknologiniveauet (Tier 1-5) for avancerede items og udstyr.
public enum TechnologyTier {
    TIER1("Tier 1"),
    TIER2("Tier 2"),
    TIER3("Tier 3"),
    TIER4("Tier 4"),
    TIER5("Tier 5");

    private final String displayName;

    TechnologyTier(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
