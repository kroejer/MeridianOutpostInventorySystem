package org.meridianoutpost.model;

// Repræsenterer beskyttelsesudstyr (kropsudstyr) med forsvar, modstand og iltkapacitet.
public class ProtectiveEquipmentItem extends Item {
    private Integer defense;
    private Integer heatResistance;
    private Integer coldResistance;
    private Double oxygenTankCapacity;
    private final TechnologyTier techTier;

    public ProtectiveEquipmentItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType,
                                   int maxStackable, Integer defense, Integer heatResistance, Integer coldResistance,
                                   Double oxygenTankCapacity, TechnologyTier techTier) {
        super(id, name, description, value, weight, itemType, maxStackable);
        this.defense = defense;
        this.heatResistance = heatResistance;
        this.coldResistance = coldResistance;
        this.oxygenTankCapacity = oxygenTankCapacity;
        this.techTier = techTier;
    }

    // Beskyttelsesudstyr kan altid udstyres på kroppen (uafhængigt af HandType)
    @Override
    public boolean isEquipable() {
        return true;
    }

    @Override
    public boolean isBodyEquipment() {
        return true;
    }

    public Integer getDefense() {
        return defense;
    }

    public Integer getHeatResistance() {
        return heatResistance;
    }

    public Integer getColdResistance() {
        return coldResistance;
    }

    public Double getOxygenTankCapacity() {
        return oxygenTankCapacity;
    }

    public TechnologyTier getTechTier() {
        return techTier;
    }

    public void setDefense(Integer defense) {
        this.defense = defense;
    }

    public void setHeatResistance(Integer heatResistance) {
        this.heatResistance = heatResistance;
    }

    public void setColdResistance(Integer coldResistance) {
        this.coldResistance = coldResistance;
    }

    public void setOxygenTankCapacity(Double oxygenTankCapacity) {
        this.oxygenTankCapacity = oxygenTankCapacity;
    }

    // Formaterer forsvar, temperaturmodstand, ilttank og teknologiniveau til visning i CLI
    @Override
    public String getStatsSummary() {
        String tier = techTier != null ? techTier.getDisplayName() : "-";
        double o2 = oxygenTankCapacity != null ? oxygenTankCapacity : 0.0;
        return String.format("Slot: Body | Tier: %s | Defense: %d | Heat Res: %d | Cold Res: %d | O2 Tank: %.2f",
                tier, defense != null ? defense : 0, heatResistance != null ? heatResistance : 0,
                coldResistance != null ? coldResistance : 0, o2);
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Defense: " + defense +
                ", Heat Resistance: " + heatResistance +
                ", Cold Resistance: " + coldResistance +
                ", Oxygen Tank Capacity: " + oxygenTankCapacity +
                ", Technology Tier: " + techTier;
    }
}
