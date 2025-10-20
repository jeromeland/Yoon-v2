package sn.edu.isepat.Yoon.enums;

public enum TypeNotification {

    // Notifications liées aux textes juridiques et à l'application
    MISE_A_JOUR_TEXTE_JURIDIQUE,
    MISE_A_JOUR_APPLICATION,
    NOUVEAU_DOCUMENT,
    RAPPEL,

    // Notifications liées aux inscriptions
    INSCRIPTION_VALIDEE,
    INSCRIPTION_REJETEE,

    // Notifications liées aux experts
    EXPERT_BIENVENUE,
    EXPERT_BARREAU_VALIDE,
    EXPERT_BARREAU_REJETE,
    EXPERT_CERTIFIE,
    EXPERT_PROFIL_INCOMPLET,

    // Notifications liées aux consultations
    CONSULTATION_NOUVELLE,
    CONSULTATION_ACCEPTEE,
    CONSULTATION_REFUSEE,
    CONSULTATION_TERMINEE,
    CONSULTATION_RAPPEL,

    // Notifications liées aux évaluations
    EVALUATION_NOUVELLE,
    EVALUATION_REPONSE,

    // Notifications liées aux paiements
    PAIEMENT_RECU,
    PAIEMENT_ENVOYE,
    PAIEMENT_ECHOUE,

    // Notifications liées aux messages et discussions
    MESSAGE_DISCUSSION,
    MESSAGE_NOUVEAU,

    // Notifications système
    SYSTEME_MAINTENANCE,
    SYSTEME_MISE_A_JOUR,
    SYSTEME_ALERTE,

    // Notifications liées au compte
    COMPTE_SUSPENDU,
    COMPTE_REACTIVE
}
