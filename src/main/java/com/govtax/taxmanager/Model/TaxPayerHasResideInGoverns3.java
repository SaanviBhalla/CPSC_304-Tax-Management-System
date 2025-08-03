package com.govtax.taxmanager.Model;

public class TaxPayerHasResideInGoverns3 {
    private int tpID;
    private double Income;
    private String name;
    private int taxFiledStatus;
    private String tier;
    private double incomePercent;
    private String country;

    // Constructor
    public TaxPayerHasResideInGoverns3(int tpID, double income, String name, int taxFiledStatus,
                                       String tier, double incomePercent, String country) {
        this.tpID = tpID;
        this.Income = income;
        this.name = name;
        this.taxFiledStatus = taxFiledStatus;
        this.tier = tier;
        this.incomePercent = incomePercent;
        this.country = country;
    }

    public int getTpID() {
        return tpID;
    }

    public void setTpID(int tpID) {
        this.tpID = tpID;
    }

    public double getIncome() {
        return Income;
    }

    public void setIncome(double income) {
        this.Income = income;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTaxFiledStatus() {
        return taxFiledStatus;
    }

    public void setTaxFiledStatus(int taxFiledStatus) {
        this.taxFiledStatus = taxFiledStatus;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public double getIncomePercent() {
        return incomePercent;
    }

    public void setIncomePercent(double incomePercent) {
        this.incomePercent = incomePercent;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
