package com.govtax.taxmanager.Model;

public class AssetsHave {
    private int tpID;
    private int assetID;
    private int utilized;
    private double cost;

    public AssetsHave(int tpID, int assetID, int utilized, double cost) {
        this.tpID = tpID;
        this.assetID = assetID;
        this.utilized = utilized;
        this.cost = cost;
    }

    public int getTpID() {
        return tpID;
    }

    public void setTpID(int tpID) {
        this.tpID = tpID;
    }

    public int getAssetID() {
        return assetID;
    }

    public void setAssetID(int assetID) {
        this.assetID = assetID;
    }

    public int getUtilized() {
        return utilized;
    }

    public void setUtilized(int utilized) {
        this.utilized = utilized;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }
}