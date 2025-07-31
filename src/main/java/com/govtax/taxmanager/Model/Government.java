package com.govtax.taxmanager.Model;

public class Government {
    private String country;
    private float budget;
    private String password;

    public Government(String country, float budget, String password) {
        this.country = country;
        this.budget = budget;
        this.password = password;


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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
