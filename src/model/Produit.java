package model;

public class Produit {
    private String ref;
    private String designation;
    private double prixUnit;

    public Produit(String ref, String designation, double prixUnit) {
        this.ref = ref;
        this.designation = designation;
        this.prixUnit = prixUnit;
    }

    public String getRef() {
        return ref;
    }

    public String getDesignation() {
        return designation;
    }

    public double getPrixUnit() {
        return prixUnit;
    }
}