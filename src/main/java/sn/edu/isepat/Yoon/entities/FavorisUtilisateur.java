package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "favoris_utilisateurs",
        indexes = {
                @Index(name = "idx_utilisateur_id", columnList = "utilisateur_id"),
                @Index(name = "idx_article_id", columnList = "article_id"),
                @Index(name = "idx_date_ajout", columnList = "date_ajout")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_utilisateur_article",
                        columnNames = {"utilisateur_id", "article_id"})
        })
public class FavorisUtilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Lob
    @Column(name = "note_personnelle")
    private String notePersonnelle;

    @Column(name = "tags", length = 500)
    private String tags;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_ajout", nullable = false)
    private Instant dateAjout;

    @PrePersist
    protected void onCreate() {
        if (dateAjout == null) {
            dateAjout = Instant.now();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FavorisUtilisateur)) return false;
        FavorisUtilisateur that = (FavorisUtilisateur) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}