package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import sn.edu.isepat.Yoon.enums.TypeMessage;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "messages", indexes = {
        @Index(name = "idx_message_consultation", columnList = "consultation_id"),
        @Index(name = "idx_message_expediteur", columnList = "expediteur_id"),
        @Index(name = "idx_message_date", columnList = "date_envoi"),
        @Index(name = "idx_message_lu", columnList = "lu")
})
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultation_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ToString.Exclude
    private Consultation consultation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expediteur_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Utilisateur expediteur;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "type_message", nullable = false, length = 20)
    private TypeMessage typeMessage = TypeMessage.TEXTE;

    @Column(name = "contenu", nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "fichier_url", length = 500)
    private String fichierUrl;

    @Column(name = "fichier_nom", length = 255)
    private String fichierNom;

    @Column(name = "fichier_type", length = 100)
    private String fichierType;

    @Column(name = "fichier_taille")
    private Long fichierTaille;

    @Column(name = "date_envoi", nullable = false, updatable = false)
    private Instant dateEnvoi;

    @Column(name = "date_lecture")
    private Instant dateLecture;

    @Builder.Default
    @Column(name = "lu", nullable = false)
    private Boolean lu = false;

    @Builder.Default
    @Column(name = "supprime", nullable = false)
    private Boolean supprime = false;

    @Column(name = "date_suppression")
    private Instant dateSuppression;

    @Version
    @Column(name = "version")
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (dateEnvoi == null) {
            dateEnvoi = Instant.now();
        }
        if (lu == null) {
            lu = false;
        }
        if (supprime == null) {
            supprime = false;
        }
        if (typeMessage == null) {
            typeMessage = TypeMessage.TEXTE;
        }
    }

    // Méthodes métier
    public void marquerCommeLu() {
        if (!this.lu) {
            this.lu = true;
            this.dateLecture = Instant.now();
        }
    }

    public void supprimer() {
        this.supprime = true;
        this.dateSuppression = Instant.now();
    }

    public boolean estDuCitoyen() {
        return this.expediteur.getId().equals(this.consultation.getCitoyen().getId());
    }

    public boolean estDeLExpert() {
        return this.expediteur.getId().equals(this.consultation.getExpert().getUtilisateur().getId());
    }

    public boolean aUnFichier() {
        return fichierUrl != null && !fichierUrl.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Message)) return false;
        Message message = (Message) o;
        return id != null && id.equals(message.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
}
}
