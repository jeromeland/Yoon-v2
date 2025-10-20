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
@Table(name = "jurisprudence")
public class Jurisprudence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "numero_decision", nullable = false, length = 100)
    private String numeroDecision;

    @Column(name = "juridiction", nullable = false, length = 200)
    private String juridiction;

    @Column(name = "formation", length = 200)
    private String formation;

    @Column(name = "date_decision", nullable = false)
    private LocalDate dateDecision;

    @Lob
    @Column(name = "resume", nullable = false)
    private String resume;

    @Lob
    @Column(name = "contenu_integral")
    private String contenuIntegral;

    @Column(name = "parties", length = 500)
    private String parties;

    @Lob
    @Column(name = "mots_cles")
    private String motsCles;

    @Column(name = "publication_officielle", length = 200)
    private String publicationOfficielle;

    @ColumnDefault("'MOYENNE'")
    @Lob
    @Column(name = "importance")
    private String importance;

    @ColumnDefault("0")
    @Column(name = "archive")
    private Boolean archive;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

}