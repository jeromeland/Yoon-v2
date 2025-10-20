




package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "statistiques_quotidiennes")
public class StatistiquesQuotidienne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "date_stat", nullable = false)
    private LocalDate dateStat;

    @ColumnDefault("0")
    @Column(name = "nombre_recherches")
    private Integer nombreRecherches;

    @ColumnDefault("0")
    @Column(name = "nombre_utilisateurs_actifs")
    private Integer nombreUtilisateursActifs;

    @ColumnDefault("0")
    @Column(name = "nombre_nouveaux_utilisateurs")
    private Integer nombreNouveauxUtilisateurs;

    @ColumnDefault("0")
    @Column(name = "nombre_consultations")
    private Integer nombreConsultations;

    @ColumnDefault("0")
    @Column(name = "nombre_textes_consultes")
    private Integer nombreTextesConsultes;

    @ColumnDefault("0")
    @Column(name = "nombre_annotations")
    private Integer nombreAnnotations;

    @ColumnDefault("0")
    @Column(name = "nombre_notifications")
    private Integer nombreNotifications;

    @ColumnDefault("0")
    @Column(name = "nombre_evaluations")
    private Integer nombreEvaluations;

    @ColumnDefault("0")
    @Column(name = "temps_moyen_recherche_ms")
    private Integer tempsMoyenRechercheMs;

    @Lob
    @Column(name = "domaines_plus_consultes")
    private String domainesPlusConsultes;

    @Lob
    @Column(name = "mots_cles_tendance")
    private String motsClesTendance;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_calcul", nullable = false)
    private Instant dateCalcul;

}