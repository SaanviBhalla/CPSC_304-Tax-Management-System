package com.govtax.taxmanager.Model;

public class Organisation2 {
    private int tpID;
    private String sector;

    public Organisation2(int tpID, String sector) {
        this.tpID = tpID;
        this.sector = sector;
    }

    public int getTpID() {
        return tpID;
    }

    public void setTpID(int tpID) {
        this.tpID = tpID;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }
}
