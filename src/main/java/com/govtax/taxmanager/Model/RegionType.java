package com.govtax.taxmanager.Model;

public class RegionType {
    private String tier;
    private double multiplier;

    public RegionType(String tier, double multiplier) {
        this.tier = tier;
        this.multiplier = multiplier;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(double multiplier) {
        this.multiplier = multiplier;
    }
}