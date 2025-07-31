package com.govtax.taxmanager.Model;
import java.time.LocalDate;

public class Individual1 {
    private LocalDate dateOfBirth;
    private int isTaxable; // or boolean if you prefer

    public Individual1(LocalDate dateOfBirth, int isTaxable) {
        this.dateOfBirth = dateOfBirth;
        this.isTaxable = isTaxable;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public int getIsTaxable() {
        return isTaxable;
    }

    public void setIsTaxable(int isTaxable) {
        this.isTaxable = isTaxable;
    }
}