package org.meridianoutpost.model;

// Angiver hvilken håndtype et håndholdt item kræver for at kunne udstyres.
public enum HandType {
    MAIN_HAND("Main Hand"),
    OFF_HAND("Off Hand"),
    TWO_HANDED("Two-Handed");

    private final String displayName;

    HandType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
