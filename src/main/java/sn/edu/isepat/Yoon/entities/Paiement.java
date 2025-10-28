package sn.edu.isepat.Yoon.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import sn.edu.isepat.Yoon.enums.ModePaiement;
import sn.edu.isepat.Yoon.enums.StatutPaiement;

import java.math.BigDecimal;
import java.time.Instant;

// ============= Paiement =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "paiements", indexes = {
        @Index(name = "idx_paiement_consultation", columnList = "consultation_id"),
        @Index(name = "idx_paiement_statut", columnList = "statut"),
        @Index(name = "idx_paiement_transaction", columnList = "transaction_id"),
        @Index(name = "idx_paiement_date", columnList = "date_paiement")
})
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ToString.Exclude
    private Consultation consultation;

    @Column(name = "montant", nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(name = "devise", nullable = false, length = 3)
    @Builder.Default
    private String devise = "XOF";

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false, length = 50)
    private ModePaiement modePaiement;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "statut", nullable = false, length = 50)
    private StatutPaiement statut = StatutPaiement.EN_ATTENTE;

    @Column(name = "transaction_id", unique = true, length = 255)
    private String transactionId;

    @Column(name = "reference_externe", length = 255)
    private String referenceExterne;

    @Column(name = "numero_paiement", length = 50)
    private String numeroPaiement;

    @Column(name = "date_paiement")
    private Instant datePaiement;

    @Column(name = "date_confirmation")
    private Instant dateConfirmation;

    @Column(name = "date_expiration")
    private Instant dateExpiration;

    @Column(name = "frais_transaction", precision = 10, scale = 2)
    private BigDecimal fraisTransaction;

    @Column(name = "montant_net", precision = 10, scale = 2)
    private BigDecimal montantNet;

    @Column(name = "details_paiement", columnDefinition = "TEXT")
    private String detailsPaiement;

    @Column(name = "message_erreur", columnDefinition = "TEXT")
    private String messageErreur;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;

    @Version
    @Column(name = "version")
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (dateCreation == null) {
            dateCreation = Instant.now();
        }
        if (statut == null) {
            statut = StatutPaiement.EN_ATTENTE;
        }
        if (devise == null) {
            devise = "XOF";
        }
        // Générer un ID de transaction unique
        if (transactionId == null) {
            transactionId = "TXN_" + System.currentTimeMillis() + "_" + id;
        }
    }

    public void initier() {
        this.statut = StatutPaiement.INITIE;
        this.datePaiement = Instant.now();
    }

    public void confirmer() {
        this.statut = StatutPaiement.CONFIRME;
        this.dateConfirmation = Instant.now();

        // Calculer le montant net (montant - frais)
        if (fraisTransaction != null) {
            this.montantNet = this.montant.subtract(fraisTransaction);
        } else {
            this.montantNet = this.montant;
        }
    }

    public void echouer(String erreur) {
        this.statut = StatutPaiement.ECHOUE;
        this.messageErreur = erreur;
    }

    public void annuler() {
        if (!this.statut.estFinal()) {
            this.statut = StatutPaiement.ANNULE;
        }
    }

    public void rembourser() {
        if (this.statut == StatutPaiement.CONFIRME) {
            this.statut = StatutPaiement.REMBOURSE;
        }
    }

    public boolean estReussi() {
        return this.statut.estReussi();
    }

    public boolean peutEtreAnnule() {
        return !this.statut.estFinal();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Paiement)) return false;
        Paiement paiement = (Paiement) o;
        return id != null && id.equals(paiement.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
}
}
