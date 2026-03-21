package edu.fauser.labs3.quadri_v2;

public class Dimensione {
    private final double larghezza;
    private final double altezza;
    private final double spessore; // = 0 se non noto o non rilevante

    public Dimensione(double larghezza, double altezza, double spessore) {
        this.larghezza = larghezza;
        this.altezza = altezza;
        this.spessore = spessore;
    }

    public double getLarghezza() {
        return larghezza;
    }

    public double getAltezza() {
        return altezza;
    }

    public double getSpessore() {
        return spessore;
    }

    @Override
    public String toString() {
        if(spessore == 0){
            return String.format("%.2f x %.2f cm (L x A)",  larghezza, altezza);
        }
        else {
            return String.format("%.2f x %.2f x %.2f cm (L x A x S)",  larghezza, altezza, spessore);
        }
    }
}
