package com.govtax.taxmanager.Model;

public class TaxPayerHasResideInGoverns2 {
    private int taxFiledStatus;
    private double fine;

    public TaxPayerHasResideInGoverns2(int taxFiledStatus, double fine) {
        this.taxFiledStatus = taxFiledStatus;
        this.fine = fine;
    }

    public int getTaxFiledStatus() {
        return taxFiledStatus;
    }

    public void setTaxFiledStatus(int taxFiledStatus) {
        this.taxFiledStatus = taxFiledStatus;
    }

    public double getFine() {
        return fine;
    }

    public void setFine(double fine) {
        this.fine = fine;
    }
}