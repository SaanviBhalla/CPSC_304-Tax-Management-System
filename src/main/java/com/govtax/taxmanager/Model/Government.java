package com.govtax.taxmanager.Model;

public class Government {
    private String country;
    private float budget;

    public Government(String country, float budget) {
        this.country = country;
        this.budget = budget;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public float getBudget() {
        return budget;
    }

    public void setBudget(float budget) {
        this.budget = budget;
    }
}
