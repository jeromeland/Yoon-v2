package sn.edu.isepat.Yoon.enums;

/**
 * Énumération des types d'actions trackées dans l'application
 */
public enum TypeAction {
    // Authentification
    CONNEXION("Connexion utilisateur"),
    DECONNEXION("Déconnexion utilisateur"),
    INSCRIPTION("Inscription nouvel utilisateur"),

    // Recherche
    RECHERCHE("Recherche effectuée"),
    RECHERCHE_AVANCEE("Recherche avancée"),

    // Consultation
    CONSULTATION_TEXTE("Consultation d'un texte juridique"),
    CONSULTATION_DOMAINE("Consultation d'un domaine juridique"),
    TELECHARGEMENT_TEXTE("Téléchargement d'un texte"),

    // Annotations
    CREATION_ANNOTATION("Création d'une annotation"),
    MODIFICATION_ANNOTATION("Modification d'une annotation"),
    SUPPRESSION_ANNOTATION("Suppression d'une annotation"),

    // Évaluations
    AJOUT_EVALUATION("Ajout d'une évaluation"),
    MODIFICATION_EVALUATION("Modification d'une évaluation"),

    // Notifications
    LECTURE_NOTIFICATION("Lecture d'une notification"),

    // Favoris
    AJOUT_FAVORI("Ajout aux favoris"),
    SUPPRESSION_FAVORI("Suppression des favoris"),

    // Profil
    MODIFICATION_PROFIL("Modification du profil"),
    CHANGEMENT_PHOTO("Changement de photo de profil"),

    // Autres
    PARTAGE("Partage de contenu"),
    SIGNALEMENT("Signalement de contenu"),
    EXPORT_DONNEES("Export de données");

    private final String description;

    TypeAction(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}