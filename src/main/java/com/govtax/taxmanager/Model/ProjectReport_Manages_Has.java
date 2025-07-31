package com.govtax.taxmanager.Model;

import java.util.Date;

public class ProjectReport_Manages_Has {
    private int prID;
    private Date reportDate;
    private float remainingFunding;
    private float investment;
    private String country;
    private String completionStatus;
    private int pID;

    public ProjectReport_Manages_Has(int prID, Date reportDate, float remainingFunding,
                                     float investment, String country, String completionStatus, int pID) {
        this.prID = prID;
        this.reportDate = reportDate;
        this.remainingFunding = remainingFunding;
        this.investment = investment;
        this.country = country;
        this.completionStatus = completionStatus;
        this.pID = pID;
    }

    public int getPrID() {
        return prID;
    }

    public void setPrID(int prID) {
        this.prID = prID;
    }

    public Date getReportDate() {
        return reportDate;
    }

    public void setReportDate(Date reportDate) {
        this.reportDate = reportDate;
    }

    public float getRemainingFunding() {
        return remainingFunding;
    }

    public void setRemainingFunding(float remainingFunding) {
        this.remainingFunding = remainingFunding;
    }

    public float getInvestment() {
        return investment;
    }

    public void setInvestment(float investment) {
        this.investment = investment;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCompletionStatus() {
        return completionStatus;
    }

    public void setCompletionStatus(String completionStatus) {
        this.completionStatus = completionStatus;
    }

    public int getPID() {
        return pID;
    }

    public void setPID(int pID) {
        this.pID = pID;
    }
}
