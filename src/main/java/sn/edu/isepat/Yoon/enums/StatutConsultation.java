package sn.edu.isepat.Yoon.enums;

public enum StatutConsultation {
    DEMANDE("Demande envoyée"),
    ACCEPTEE("Acceptée par l'expert"),
    REFUSEE("Refusée par l'expert"),
    EN_ATTENTE_PAIEMENT("En attente de paiement"),
    PAIEMENT_CONFIRME("Paiement confirmé"),
    EN_COURS("Consultation en cours"),
    TERMINEE("Consultation terminée"),
    EVALUEE("Évaluée"),
    ANNULEE_CITOYEN("Annulée par le citoyen"),
    ANNULEE_EXPERT("Annulée par l'expert");

    private final String description;

    StatutConsultation(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean peutEtreAnnulee() {
        return this == DEMANDE || this == ACCEPTEE || this == EN_ATTENTE_PAIEMENT;
    }

    public boolean estTerminee() {
        return this == TERMINEE || this == EVALUEE ||
                this == ANNULEE_CITOYEN || this == ANNULEE_EXPERT;
    }

    public boolean necessitePaiement() {
        return this == ACCEPTEE || this == EN_ATTENTE_PAIEMENT;
    }
}