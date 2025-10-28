package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

// ============= DocumentConsultation =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "documents_consultation", indexes = {
        @Index(name = "idx_doc_consultation", columnList = "consultation_id"),
        @Index(name = "idx_doc_uploadeur", columnList = "uploadeur_id"),
        @Index(name = "idx_doc_date", columnList = "date_upload")
})
public class DocumentConsultation {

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
    @JoinColumn(name = "uploadeur_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Utilisateur uploadeur;

    @Column(name = "nom_fichier", nullable = false, length = 255)
    private String nomFichier;

    @Column(name = "nom_original", nullable = false, length = 255)
    private String nomOriginal;

    @Column(name = "chemin_fichier", nullable = false, length = 500)
    private String cheminFichier;

    @Column(name = "type_mime", length = 100)
    private String typeMime;

    @Column(name = "taille_octets")
    private Long tailleOctets;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "date_upload", nullable = false, updatable = false)
    private Instant dateUpload;

    @Builder.Default
    @Column(name = "confidentiel", nullable = false)
    private Boolean confidentiel = true;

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
        if (dateUpload == null) {
            dateUpload = Instant.now();
        }
        if (confidentiel == null) {
            confidentiel = true;
        }
        if (supprime == null) {
            supprime = false;
        }
    }

    public void supprimer() {
        this.supprime = true;
        this.dateSuppression = Instant.now();
    }

    public String getTailleFormatee() {
        if (tailleOctets == null) return "0 KB";

        double ko = tailleOctets / 1024.0;
        if (ko < 1024) {
            return String.format("%.2f KB", ko);
        }

        double mo = ko / 1024.0;
        return String.format("%.2f MB", mo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentConsultation)) return false;
        DocumentConsultation that = (DocumentConsultation) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

