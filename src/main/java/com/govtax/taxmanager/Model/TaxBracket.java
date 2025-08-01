package com.govtax.taxmanager.Model;

public class TaxBracket {
    private String bracketTier;
    private int maxAmount;

    public TaxBracket(String bracketTier, int maxAmount) {
        this.bracketTier = bracketTier;
        this.maxAmount = maxAmount;
    }


    public String getBracketTier() {
        return bracketTier;
    }

    public void setBracketTier(String bracketTier) {
        this.bracketTier = bracketTier;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(int maxAmount) {
        this.maxAmount = maxAmount;
    }
}