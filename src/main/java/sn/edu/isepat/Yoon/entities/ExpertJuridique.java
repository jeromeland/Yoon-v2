package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "experts_juridiques", indexes = {
        @Index(name = "idx_numero_barreau", columnList = "numero_barreau"),
        @Index(name = "idx_certifie", columnList = "certifie"),
        @Index(name = "idx_evaluation", columnList = "evaluation_moyenne"),
        @Index(name = "idx_specialites", columnList = "specialites")
})
public class ExpertJuridique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Utilisateur utilisateur;

    @Column(unique = true, name = "numero_barreau", length = 100, nullable = false)
    private String numeroBarreau;

//    @Column(name = "numero_cni")
    private Integer numeroCni;

    @ElementCollection
    @CollectionTable(name = "expert_specialites", joinColumns = @JoinColumn(name = "expert_id"))
    @Column(name = "specialite", length = 255)
    private Set<String> specialites;

    @Column(name = "experience_annees")
    private Integer experienceAnnees;

    @Column(name = "tarif_consultation", precision = 10, scale = 2)
    private Integer tarifConsultation;

    @ColumnDefault("'XOF'")
    @Column(name = "devise", length = 3)
    private String devise;

    // FIXED: Removed @Lob annotation
    @Column(name = "disponibilite", columnDefinition = "TEXT")
    private String disponibilite;

    // FIXED: Removed @Lob annotation
    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "cabinet_nom", length = 200)
    private String cabinetNom;

    // FIXED: Removed @Lob annotation
    @Column(name = "cabinet_adresse", columnDefinition = "TEXT")
    private String cabinetAdresse;

    @Column(name = "cabinet_telephone", length = 20)
    private String cabinetTelephone;

    @Column(name = "cabinet_email", length = 255)
    private String cabinetEmail;

    @Column(name = "ville")
    private String ville;

    @ElementCollection
    @CollectionTable(name = "expert_langues", joinColumns = @JoinColumn(name = "expert_id"))
    @Column(name = "langue", length = 100)
    private Set<String> languesParlees;

    @ColumnDefault("0.00")
    @Column(name = "evaluation_moyenne", precision = 3, scale = 2)
    private BigDecimal evaluationMoyenne;

    @ColumnDefault("0")
    @Column(name = "nombre_evaluations")
    private Integer nombreEvaluations;

    @ColumnDefault("0")
    @Column(name = "nombre_consultations")
    private Integer nombreConsultations;

    @ColumnDefault("false")
    @Column(name = "certifie")
    private Boolean certifie;

    @Column(name = "date_certification")
    private LocalDate dateCertification;

    @Column(name = "date_verification_barreau")
    private LocalDate dateVerificationBarreau;

    @Column(name = "statut_verification_barreau")
    @Enumerated(EnumType.STRING)
    private StatutVerification statutVerificationBarreau;

    @Column(name = "date_inscription", nullable = false, updatable = false)
    private Instant dateInscription;

    @Column(name = "date_mise_a_jour")
    private Instant dateMiseAJour;

    @Column(name = "actif")
    @Builder.Default
    private Boolean actif = true;

    @Column(name = "diplomes", columnDefinition = "TEXT")
    private String diplomes;

    @Column(name = "certifications_additionnelles", columnDefinition = "TEXT")
    private String certificationsAdditionnelles;

    @Version
    @Column(name = "version")
    private Long version;

    // Enum pour le statut de vérification
    public enum StatutVerification {
        EN_ATTENTE,
        VERIFIE,
        REJETE,
        EXPIRE
    }

    @PrePersist
    protected void onCreate() {
        if (dateInscription == null) {
            dateInscription = Instant.now();
        }
        if (evaluationMoyenne == null) {
            evaluationMoyenne = BigDecimal.ZERO;
        }
        if (nombreEvaluations == null) {
            nombreEvaluations = 0;
        }
        if (nombreConsultations == null) {
            nombreConsultations = 0;
        }
        if (certifie == null) {
            certifie = false;
        }
        if (actif == null) {
            actif = true;
        }
        if (devise == null) {
            devise = "XOF";
        }
        if (statutVerificationBarreau == null) {
            statutVerificationBarreau = StatutVerification.EN_ATTENTE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        dateMiseAJour = Instant.now();
    }

    // Méthodes utilitaires
    public boolean estVerifie() {
        return statutVerificationBarreau == StatutVerification.VERIFIE;
    }

    public boolean estCertifie() {
        return Boolean.TRUE.equals(certifie);
    }

    public boolean estActif() {
        return Boolean.TRUE.equals(actif) &&
                utilisateur != null &&
                utilisateur.isEnabled();
    }

    public void validerNumeroBarreau() {
        this.statutVerificationBarreau = StatutVerification.VERIFIE;
        this.dateVerificationBarreau = LocalDate.now();
    }

    public void rejeterNumeroBarreau() {
        this.statutVerificationBarreau = StatutVerification.REJETE;
        this.dateVerificationBarreau = LocalDate.now();
        this.actif = false;
    }

    public void certifier() {
        this.certifie = true;
        this.dateCertification = LocalDate.now();
    }

    public String getNomCompletExpert() {
        if (utilisateur != null) {
            return utilisateur.getNomComplet();
        }
        return "Expert Non Identifié";
    }

    public void incrementerConsultations() {
        if (this.nombreConsultations == null) {
            this.nombreConsultations = 0;
        }
        this.nombreConsultations++;
    }

    public void mettreAJourEvaluation(BigDecimal nouvelleNote) {
        if (this.nombreEvaluations == null || this.nombreEvaluations == 0) {
            this.evaluationMoyenne = nouvelleNote;
            this.nombreEvaluations = 1;
        } else {
            BigDecimal totalActuel = this.evaluationMoyenne.multiply(BigDecimal.valueOf(this.nombreEvaluations));
            BigDecimal nouveauTotal = totalActuel.add(nouvelleNote);
            this.nombreEvaluations++;
            this.evaluationMoyenne = nouveauTotal.divide(BigDecimal.valueOf(this.nombreEvaluations), 2, BigDecimal.ROUND_HALF_UP);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExpertJuridique)) return false;
        ExpertJuridique that = (ExpertJuridique) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}