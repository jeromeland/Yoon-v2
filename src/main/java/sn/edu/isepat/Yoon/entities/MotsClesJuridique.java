package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "mots_cles_juridiques")
public class MotsClesJuridique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "terme", nullable = false, length = 200)
    private String terme;

    @ColumnDefault("0")
    @Column(name = "frequence_utilisation")
    private Integer frequenceUtilisation;

    @Lob
    @Column(name = "synonymes")
    private String synonymes;

    @Column(name = "categorie", length = 100)
    private String categorie;

    @ColumnDefault("'FR'")
    @Lob
    @Column(name = "langue")
    private String langue;

    @ColumnDefault("1")
    @Column(name = "actif")
    private Boolean actif;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @Column(name = "date_derniere_utilisation")
    private Instant dateDerniereUtilisation;

}