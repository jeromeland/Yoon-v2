package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.elasticsearch.annotations.Setting;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "articles")
@Setting(settingPath = "/elasticsearch/article-settings.json")
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "numero_article", nullable = false, length = 50)
    private String numeroArticle;

    @Column(name = "titre_article", length = 500)
    private String titreArticle;

    @Lob
    @Column(name = "contenu_article",columnDefinition = "MEDIUMTEXT", nullable = false  )
    private String contenuArticle;

    @Column(name = "position_ordre", nullable = false)
    private Integer positionOrdre;

    @ColumnDefault("1")
    @Column(name = "niveau_hierarchie")
    private Integer niveauHierarchie;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "parent_article_id")
    private Article parentArticle;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

}