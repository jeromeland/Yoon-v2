package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.*;
import sn.edu.isepat.Yoon.enums.TypeNotification;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "titre", nullable = false, length = 200)
    private String titre;

    @Lob
    @Column(name = "contenu", nullable = false)
    private String contenu;

    @Column(name = "lien_action", length = 500)
    private String lienAction;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private TypeNotification type;

    @Column(name = "priorite", length = 50)
    private String priorite = "NORMALE";

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;

    @Column(name = "lue", nullable = false)
    private Boolean lue = false;

    @Column(name = "archive", nullable = false)
    private Boolean archive = false;

    @Lob
    @Column(name = "meta")
    private String meta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @PrePersist
    protected void onCreate() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        if (lue == null) {
            lue = false;
        }
        if (archive == null) {
            archive = false;
        }
        if (priorite == null) {
            priorite = "NORMALE";
}
}
}
