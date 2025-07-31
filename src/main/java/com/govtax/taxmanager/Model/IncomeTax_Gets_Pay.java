package com.govtax.taxmanager.Model;

import java.util.Date;

public class IncomeTax_Gets_Pay {
    private int itID;
    private float amount;
    private String country;
    private Date datePaid;
    private int tpID;

    public IncomeTax_Gets_Pay(int itID, float amount, String country, Date datePaid, int tpID) {
        this.itID = itID;
        this.amount = amount;
        this.country = country;
        this.datePaid = datePaid;
        this.tpID = tpID;
    }

    public int getItID() {
        return itID;
    }

    public void setItID(int itID) {
        this.itID = itID;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Date getDatePaid() {
        return datePaid;
    }

    public void setDatePaid(Date datePaid) {
        this.datePaid = datePaid;
    }

    public int getTpID() {
        return tpID;
    }

    public void setTpID(int tpID) {
        this.tpID = tpID;
    }
}
