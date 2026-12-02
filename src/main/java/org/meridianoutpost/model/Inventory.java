package org.meridianoutpost.model;

public class Inventory {
    private Double weight;
    private int itemSlots;

    public Inventory(Double weight, int itemSlots) throws IllegalArgumentException {
        if (weight > 60) {
            throw new IllegalArgumentException("Din inventory må ikke veje over 60 kilo!");
        } else if (weight < 0) {
            throw new IllegalArgumentException("Din inventory vægt må ikke være negativ");
        } else if (weight == null) {
            throw new IllegalArgumentException("Din inventory vægt skal initialiseres");
        } else {
            this.weight = weight;
        }

    }
}
