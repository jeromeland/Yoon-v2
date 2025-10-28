package sn.edu.isepat.Yoon.entities;

import co.elastic.clients.elasticsearch.inference.Message;
import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import sn.edu.isepat.Yoon.enums.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "consultations", indexes = {
        @Index(name = "idx_consultation_statut", columnList = "statut"),
        @Index(name = "idx_consultation_date_demande", columnList = "date_demande"),
        @Index(name = "idx_consultation_date_rdv", columnList = "date_rendez_vous"),
        @Index(name = "idx_consultation_citoyen", columnList = "citoyen_id"),
        @Index(name = "idx_consultation_expert", columnList = "expert_id")
})
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    // ========== Relations ==========
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Utilisateur citoyen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ExpertJuridique expert;

    // ========== Informations de base ==========
    @Column(name = "sujet", nullable = false, length = 500)
    private String sujet;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "domaine_juridique", length = 100)
    private String domaineJuridique;

    // ========== Statut et type ==========
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 50)
    private StatutConsultation statut = StatutConsultation.DEMANDE;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "type_consultation", nullable = false, length = 50)
    private TypeConsultation typeConsultation = TypeConsultation.EN_LIGNE;

    // ========== Dates ==========
    @Column(name = "date_demande", nullable = false, updatable = false)
    private Instant dateDemande;

    @Column(name = "date_acceptation")
    private Instant dateAcceptation;

    @Column(name = "date_rendez_vous")
    private Instant dateRendezVous;

    @Column(name = "date_debut_reelle")
    private Instant dateDebutReelle;

    @Column(name = "date_fin_reelle")
    private Instant dateFinReelle;

    @Column(name = "date_annulation")
    private Instant dateAnnulation;

    @Column(name = "motif_annulation", columnDefinition = "TEXT")
    private String motifAnnulation;

    // ========== Durée ==========
    @Column(name = "duree_prevue_minutes")
    private Integer dureePrevueMinutes;

    @Column(name = "duree_reelle_minutes")
    private Integer dureeReelleMinutes;

    // ========== Paiement ==========
    @Column(name = "montant", precision = 10, scale = 2)
    private Integer montant;

    @Column(name = "devise", length = 3)
    @Builder.Default
    private String devise = "XOF";

    @OneToOne(mappedBy = "consultation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private BigDecimal paiement;

    // ========== Notes et évaluation ==========
    @Column(name = "notes_expert", columnDefinition = "TEXT")
    private String notesExpert;

    @Column(name = "notes_citoyen", columnDefinition = "TEXT")
    private String notesCitoyen;

    @Column(name = "recommandations", columnDefinition = "TEXT")
    private String recommandations;

    @OneToOne(mappedBy = "consultation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Integer evaluation;

    // ========== Relations avec messages et documents ==========
    @OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Message> messages = new ArrayList<>();

    @OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DocumentConsultation> documents = new ArrayList<>();

    // ========== Informations connexion ==========
    @Column(name = "lien_visio", length = 500)
    private String lienVisio;

    @Column(name = "salle_chat_id", length = 100)
    private String salleChatId;

    // ========== Métadonnées ==========
    @Column(name = "urgente")
    @Builder.Default
    private Boolean urgente = false;

    @Column(name = "confidentielle")
    @Builder.Default
    private Boolean confidentielle = true;

    @Version
    @Column(name = "version")
    private Long version;

    // ========== Callbacks JPA ==========
    @PrePersist
    protected void onCreate() {
        if (dateDemande == null) {
            dateDemande = Instant.now();
        }
        if (statut == null) {
            statut = StatutConsultation.DEMANDE;
        }
        if (typeConsultation == null) {
            typeConsultation = TypeConsultation.EN_LIGNE;
        }
        if (devise == null) {
            devise = "XOF";
        }
        if (urgente == null) {
            urgente = false;
        }
        if (confidentielle == null) {
            confidentielle = true;
        }
        // Générer un ID unique pour la salle de chat
        if (salleChatId == null) {
            salleChatId = "chat_" + System.currentTimeMillis();
        }
    }

    // ========== Méthodes métier ==========

    public void accepter() {
        if (this.statut != StatutConsultation.DEMANDE) {
            throw new IllegalStateException("Seule une demande peut être acceptée");
        }
        this.statut = StatutConsultation.ACCEPTEE;
        this.dateAcceptation = Instant.now();
    }

    public void refuser() {
        if (this.statut != StatutConsultation.DEMANDE) {
            throw new IllegalStateException("Seule une demande peut être refusée");
        }
        this.statut = StatutConsultation.REFUSEE;
    }

    public void marquerEnAttentePaiement() {
        if (this.statut != StatutConsultation.ACCEPTEE) {
            throw new IllegalStateException("La consultation doit être acceptée");
        }
        this.statut = StatutConsultation.EN_ATTENTE_PAIEMENT;
    }

    public void confirmerPaiement() {
        if (this.statut != StatutConsultation.EN_ATTENTE_PAIEMENT) {
            throw new IllegalStateException("La consultation doit être en attente de paiement");
        }
        this.statut = StatutConsultation.PAIEMENT_CONFIRME;
    }

    public void demarrer() {
        if (this.statut != StatutConsultation.PAIEMENT_CONFIRME) {
            throw new IllegalStateException("Le paiement doit être confirmé");
        }
        this.statut = StatutConsultation.EN_COURS;
        this.dateDebutReelle = Instant.now();
    }

    public void terminer() {
        if (this.statut != StatutConsultation.EN_COURS) {
            throw new IllegalStateException("La consultation doit être en cours");
        }
        this.statut = StatutConsultation.TERMINEE;
        this.dateFinReelle = Instant.now();

        // Calculer la durée réelle
        if (this.dateDebutReelle != null) {
            long duree = (this.dateFinReelle.toEpochMilli() - this.dateDebutReelle.toEpochMilli()) / 60000;
            this.dureeReelleMinutes = (int) duree;
        }
    }

    public void annulerParCitoyen(String motif) {
        if (!this.statut.peutEtreAnnulee()) {
            throw new IllegalStateException("Cette consultation ne peut plus être annulée");
        }
        this.statut = StatutConsultation.ANNULEE_CITOYEN;
        this.dateAnnulation = Instant.now();
        this.motifAnnulation = motif;
    }

    public void annulerParExpert(String motif) {
        if (!this.statut.peutEtreAnnulee()) {
            throw new IllegalStateException("Cette consultation ne peut plus être annulée");
        }
        this.statut = StatutConsultation.ANNULEE_EXPERT;
        this.dateAnnulation = Instant.now();
        this.motifAnnulation = motif;
    }

    public void evaluer(Evaluation evaluation) {
        if (this.statut != StatutConsultation.TERMINEE) {
            throw new IllegalStateException("Seule une consultation terminée peut être évaluée");
        }
        this.evaluation = evaluation;
        this.statut = StatutConsultation.EVALUEE;
    }

    public boolean estTerminee() {
        return this.statut.estTerminee();
    }

    public boolean peutEtreAnnulee() {
        return this.statut.peutEtreAnnulee();
    }

    public boolean necessitePaiement() {
        return this.montant != null && this.montant.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean estEnCours() {
        return this.statut == StatutConsultation.EN_COURS;
    }

    public boolean peutCommencer() {
        return this.statut == StatutConsultation.PAIEMENT_CONFIRME &&
                this.dateRendezVous != null &&
                Instant.now().isAfter(this.dateRendezVous.minusSeconds(300)); // 5 minutes avant
    }

    public void ajouterMessage(Message message) {
        messages.add(message);
        message.setConsultation(this);
    }

    public void ajouterDocument(DocumentConsultation document) {
        documents.add(document);
        document.setConsultation(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Consultation)) return false;
        Consultation that = (Consultation) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Consultation{" +
                "id=" + id +
                ", sujet='" + sujet + '\'' +
                ", statut=" + statut +
                ", typeConsultation=" + typeConsultation +
                ", montant=" + montant +
                '}';
    }
}