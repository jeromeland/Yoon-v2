package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "versions_textes")
public class VersionsTexte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "texte_juridique_id", nullable = false)
    private TextesJuridique texteJuridique;

    @Column(name = "version_numero", nullable = false)
    private Integer versionNumero;

    @Column(name = "titre_version", length = 500)
    private String titreVersion;

    @Lob
    @Column(name = "contenu_archive",columnDefinition = "MEDIUMTEXT",   nullable = false)
    private String contenuArchive;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_version", nullable = false)
    private Instant dateVersion;

    @Lob
    @Column(name = "motif_modification")
    private String motifModification;

    @Column(name = "utilisateur_modification")
    private Long utilisateurModification;

    @ColumnDefault("0")
    @Column(name = "archived_by_system")
    private Boolean archivedBySystem;

}