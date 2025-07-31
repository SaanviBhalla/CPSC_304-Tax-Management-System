package com.govtax.taxmanager.Model;

public class TaxPayerHasResideInGoverns1 {
    private double income;
    private String bracketTier;

    public TaxPayerHasResideInGoverns1(double income, String bracketTier) {
        this.income = income;
        this.bracketTier = bracketTier;
    }

    public double getIncome() {
        return income;
    }

    public void setIncome(double income) {
        this.income = income;
    }

    public String getBracketTier() {
        return bracketTier;
    }

    public void setBracketTier(String bracketTier) {
        this.bracketTier = bracketTier;
    }
}