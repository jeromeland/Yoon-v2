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
@Table(name = "annotations_textes")
public class AnnotationsTexte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "article_id")
    private Article article;

    @Lob
    @Column(name = "type_annotation", nullable = false)
    private String typeAnnotation;

    @Lob
    @Column(name = "contenu", nullable = false)
    private String contenu;

    @Column(name = "position_debut")
    private Integer positionDebut;

    @Column(name = "position_fin")
    private Integer positionFin;

    @ColumnDefault("'#FFFF00'")
    @Column(name = "couleur_surlignage", length = 7)
    private String couleurSurlignage;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;

    @ColumnDefault("'PRIVE'")
    @Lob
    @Column(name = "visibilite")
    private String visibilite;

    @ColumnDefault("0")
    @Column(name = "nombre_likes")
    private Integer nombreLikes;

}