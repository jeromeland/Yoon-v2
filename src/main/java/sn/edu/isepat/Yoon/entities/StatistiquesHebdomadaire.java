package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Entité pour les statistiques hebdomadaires agrégées
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "statistiques_hebdomadaires", indexes = {
        @Index(name = "idx_date_debut_semaine", columnList = "date_debut_semaine"),
        @Index(name = "idx_annee_numero_semaine", columnList = "annee, numero_semaine")
})
public class StatistiquesHebdomadaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "annee", nullable = false)
    private Integer annee;

    @Column(name = "numero_semaine", nullable = false)
    private Integer numeroSemaine;

    @Column(name = "date_debut_semaine", nullable = false)
    private LocalDate dateDebutSemaine;

    @Column(name = "date_fin_semaine", nullable = false)
    private LocalDate dateFinSemaine;

    // Statistiques utilisateurs
    @ColumnDefault("0")
    @Column(name = "nombre_connexions")
    private Integer nombreConnexions;

    @ColumnDefault("0")
    @Column(name = "nombre_utilisateurs_actifs")
    private Integer nombreUtilisateursActifs;

    @ColumnDefault("0")
    @Column(name = "nombre_nouveaux_utilisateurs")
    private Integer nombreNouveauxUtilisateurs;

    // Statistiques recherches
    @ColumnDefault("0")
    @Column(name = "nombre_recherches")
    private Integer nombreRecherches;

    @ColumnDefault("0")
    @Column(name = "nombre_recherches_avancees")
    private Integer nombreRecherchesAvancees;

    @ColumnDefault("0")
    @Column(name = "temps_moyen_recherche_ms")
    private Integer tempsMoyenRechercheMs;

    // Statistiques consultations
    @ColumnDefault("0")
    @Column(name = "nombre_consultations")
    private Integer nombreConsultations;

    @ColumnDefault("0")
    @Column(name = "nombre_textes_consultes")
    private Integer nombreTextesConsultes;

    @ColumnDefault("0")
    @Column(name = "nombre_telechargements")
    private Integer nombreTelechargements;

    // Statistiques annotations
    @ColumnDefault("0")
    @Column(name = "nombre_annotations")
    private Integer nombreAnnotations;

    @ColumnDefault("0")
    @Column(name = "nombre_annotations_modifiees")
    private Integer nombreAnnotationsModifiees;

    @ColumnDefault("0")
    @Column(name = "nombre_annotations_supprimees")
    private Integer nombreAnnotationsSupprimees;

    // Statistiques évaluations
    @ColumnDefault("0")
    @Column(name = "nombre_evaluations")
    private Integer nombreEvaluations;

    // Statistiques notifications
    @ColumnDefault("0")
    @Column(name = "nombre_notifications")
    private Integer nombreNotifications;

    @ColumnDefault("0")
    @Column(name = "nombre_notifications_lues")
    private Integer nombreNotificationsLues;

    // Statistiques engagement
    @ColumnDefault("0")
    @Column(name = "nombre_favoris_ajoutes")
    private Integer nombreFavorisAjoutes;

    @ColumnDefault("0")
    @Column(name = "nombre_partages")
    private Integer nombrePartages;

    // Données agrégées
    @Lob
    @Column(name = "domaines_plus_consultes", columnDefinition = "TEXT")
    private String domainesPlusConsultes; // Format JSON

    @Lob
    @Column(name = "textes_plus_consultes", columnDefinition = "TEXT")
    private String textesPlusConsultes; // Format JSON

    @Lob
    @Column(name = "mots_cles_tendance", columnDefinition = "TEXT")
    private String motsClesTendance; // Format JSON

    @Lob
    @Column(name = "utilisateurs_plus_actifs", columnDefinition = "TEXT")
    private String utilisateursPlusActifs; // Format JSON

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_calcul", nullable = false)
    private Instant dateCalcul;

    @PrePersist
    protected void onCreate() {
        if (dateCalcul == null) {
            dateCalcul = Instant.now();
        }
    }
}