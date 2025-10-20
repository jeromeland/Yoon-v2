package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import sn.edu.isepat.Yoon.enums.TypeAction;

import java.time.Instant;

/**
 * Entité pour tracker toutes les actions utilisateurs en temps réel
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "actions_utilisateurs", indexes = {
        @Index(name = "idx_utilisateur_date", columnList = "utilisateur_id, date_action"),
        @Index(name = "idx_type_action", columnList = "type_action"),
        @Index(name = "idx_date_action", columnList = "date_action"),
        @Index(name = "idx_texte_juridique", columnList = "texte_juridique_id"),
        @Index(name = "idx_domaine_juridique", columnList = "domaine_juridique_id")
})
public class ActionUtilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_action", nullable = false, length = 50)
    private TypeAction typeAction;

    @Column(name = "date_action", nullable = false)
    private Instant dateAction;

    // Référence optionnelle au texte juridique concerné
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "texte_juridique_id")
    private TextesJuridique texteJuridique;

    // Référence optionnelle au domaine juridique concerné
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "domaine_juridique_id")
    private DomainesJuridique domaineJuridique;

    // Détails de l'action (JSON ou texte libre)
    @Lob
    @Column(name = "details_action", columnDefinition = "TEXT")
    private String detailsAction;

    // Mots clés de recherche (si applicable)
    @Column(name = "mots_cles_recherche", length = 500)
    private String motsClesRecherche;

    // Temps d'exécution en millisecondes (pour les recherches par exemple)
    @Column(name = "temps_execution_ms")
    private Integer tempsExecutionMs;

    // Informations techniques
    @Column(name = "adresse_ip", length = 45)
    private String adresseIp;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "dispositif", length = 50)
    private String dispositif; // MOBILE, DESKTOP, TABLETTE

    @PrePersist
    protected void onCreate() {
        if (dateAction == null) {
            dateAction = Instant.now();
        }
    }
}