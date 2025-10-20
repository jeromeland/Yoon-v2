package sn.edu.isepat.Yoon.enums;

public enum StatutPaiement {
    EN_ATTENTE("En attente"),
    INITIE("Initié"),
    EN_COURS("En cours de traitement"),
    CONFIRME("Confirmé"),
    ECHOUE("Échoué"),
    REMBOURSE("Remboursé"),
    ANNULE("Annulé");

    private final String description;

    StatutPaiement(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean estFinal() {
        return this == CONFIRME || this == ECHOUE ||
                this == REMBOURSE || this == ANNULE;
    }

    public boolean estReussi() {
        return this == CONFIRME;
    }
}
