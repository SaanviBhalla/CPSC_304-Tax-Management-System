package com.govtax.taxmanager.Model;

import java.util.Date;

public class Project_Commences {
    private int pID;
    private String managerName;
    private Date startDate;
    private Date estEndDate;
    private float initialInvestment;
    private String country;

    public Project_Commences(int pID, String managerName, Date startDate,
                             Date estEndDate, float initialInvestment, String country) {
        this.pID = pID;
        this.managerName = managerName;
        this.startDate = startDate;
        this.estEndDate = estEndDate;
        this.initialInvestment = initialInvestment;
        this.country = country;
    }

    public int getPID() {
        return pID;
    }

    public void setPID(int pID) {
        this.pID = pID;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEstEndDate() {
        return estEndDate;
    }

    public void setEstEndDate(Date estEndDate) {
        this.estEndDate = estEndDate;
    }

    public float getInitialInvestment() {
        return initialInvestment;
    }

    public void setInitialInvestment(float initialInvestment) {
        this.initialInvestment = initialInvestment;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
