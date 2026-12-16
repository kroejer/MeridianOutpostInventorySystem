package org.meridianoutpost.model;

// Repræsenterer medicinske forsyninger med helbreds- og energibonus samt skadereduktion.
public class MedicalItem extends Item {
    private Integer healthGain;
    private Integer energyGain;
    private Double damageReduction;

    public MedicalItem(Integer id, String name, String description, Double value, Double weight, ItemType itemType,
                       int maxStackable, Integer healthGain, Integer energyGain, Double damageReduction) {
        super(id, name, description, value, weight, itemType, maxStackable);
        this.healthGain = healthGain;
        this.energyGain = energyGain;
        this.damageReduction = damageReduction;
    }

    public Integer getHealthGain() {
        return healthGain;
    }

    public Integer getEnergyGain() {
        return energyGain;
    }

    public Double getDamageReduction() {
        return damageReduction;
    }

    public void setHealthGain(Integer healthGain) {
        this.healthGain = healthGain;
    }

    public void setEnergyGain(Integer energyGain) {
        this.energyGain = energyGain;
    }

    public void setDamageReduction(Double damageReduction) {
        this.damageReduction = damageReduction;
    }

    // Formaterer medicinske effekter til visning i CLI
    @Override
    public String getStatsSummary() {
        double dmgReduction = damageReduction != null ? damageReduction : 0.0;
        return String.format("Health Gain: +%d | Energy Gain: +%d | Damage Reduction: %.2f",
                healthGain != null ? healthGain : 0, energyGain != null ? energyGain : 0, dmgReduction);
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Health Gain: " + healthGain +
                ", Energy Gain: " + energyGain +
                ", Damage Reduction: " + damageReduction;
    }
}
