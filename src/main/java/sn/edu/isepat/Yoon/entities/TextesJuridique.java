package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "textes_juridiques")
public class TextesJuridique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "titre", nullable = false, length = 500)
    private String titre;

    @Lob
    @Column(name = "contenu",columnDefinition = "MEDIUMTEXT", nullable = false)
    private String contenu;

    @Column(name = "date_promulgation", nullable = false)
    private LocalDate datePromulgation;

    @Column(name = "numero_officiel", length = 100)
    private String numeroOfficiel;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "domaine_juridique_id")
    private DomainesJuridique domaineJuridique;

    @Lob
    @Column(name = "mots_cles")
    private String motsCles;

    @Column(name = "autorite_emettrice", length = 200)
    private String autoriteEmettrice;

    @Column(name = "date_publication_jo")
    private LocalDate datePublicationJo;

    @Column(name = "source_officielle", length = 500)
    private String sourceOfficielle;

    @ColumnDefault("0")
    @Column(name = "archive")
    private Boolean archive;

    @Column(name = "date_archive")
    private Instant dateArchive;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;

}