package com.govtax.taxmanager.Model;

public class Organisation1 {
        private int isTaxExempt;
        private String sector;

        public Organisation1(int isTaxExempt, String sector) {
            this.isTaxExempt = isTaxExempt;
            this.sector = sector;
        }

        public int getIsTaxExempt() {
            return isTaxExempt;
        }

        public void setIsTaxExempt(int isTaxExempt) {
            this.isTaxExempt = isTaxExempt;
        }

        public String getSector() {
            return sector;
        }

        public void setSector(String sector) {
            this.sector = sector;
        }

}
