package sn.edu.isepat.Yoon.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

// ============= Evaluation =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "evaluations", indexes = {
        @Index(name = "idx_eval_consultation", columnList = "consultation_id"),
        @Index(name = "idx_eval_expert", columnList = "expert_id"),
        @Index(name = "idx_eval_note", columnList = "note"),
        @Index(name = "idx_eval_date", columnList = "date_evaluation")
})
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ToString.Exclude
    private Consultation consultation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ExpertJuridique expert;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluateur_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Utilisateur evaluateur;

    @Column(name = "note", nullable = false, precision = 2, scale = 1)
    private BigDecimal note;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "ponctualite")
    private Integer ponctualite;

    @Column(name = "competence")
    private Integer competence;

    @Column(name = "communication")
    private Integer communication;

    @Column(name = "professionnalisme")
    private Integer professionnalisme;

    @Column(name = "date_evaluation", nullable = false, updatable = false)
    private Instant dateEvaluation;

    @Builder.Default
    @Column(name = "visible", nullable = false)
    private Boolean visible = true;

    @Builder.Default
    @Column(name = "signale", nullable = false)
    private Boolean signale = false;

    @Column(name = "motif_signalement", columnDefinition = "TEXT")
    private String motifSignalement;

    @Version
    @Column(name = "version")
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (dateEvaluation == null) {
            dateEvaluation = Instant.now();
        }
        if (visible == null) {
            visible = true;
        }
        if (signale == null) {
            signale = false;
        }
    }

    public void signaler(String motif) {
        this.signale = true;
        this.motifSignalement = motif;
        this.visible = false;
    }

    public void masquer() {
        this.visible = false;
    }

    public void afficher() {
        if (!this.signale) {
            this.visible = true;
        }
    }

    public BigDecimal getNoteMoyenne() {
        if (ponctualite == null || competence == null ||
                communication == null || professionnalisme == null) {
            return note;
        }

        int total = ponctualite + competence + communication + professionnalisme;
        return BigDecimal.valueOf(total / 4.0);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Evaluation)) return false;
        Evaluation that = (Evaluation) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
