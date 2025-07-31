package com.govtax.taxmanager.Model;
import java.util.Date;

public class Individual2 {
    private int tpID;
    private Date dateOfBirth;
    private String profession;

    // Constructor
    public Individual2(int tpID, Date dateOfBirth, String profession) {
        this.tpID = tpID;
        this.dateOfBirth = dateOfBirth;
        this.profession = profession;
    }

    public int getTpID() {
        return tpID;
    }

    public void setTpID(int tpID) {
        this.tpID = tpID;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

}
