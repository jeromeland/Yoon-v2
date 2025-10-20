package sn.edu.isepat.Yoon.enums;

public enum ModePaiement {
    WAVE("Wave"),
    ORANGE_MONEY("Orange Money"),
    FREE_MONEY("Free Money"),
    CARTE_BANCAIRE("Carte bancaire"),
    ESPECES("Espèces");

    private final String libelle;

    ModePaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public boolean estMobileMoney() {
        return this == WAVE || this == ORANGE_MONEY || this == FREE_MONEY;
    }
}
