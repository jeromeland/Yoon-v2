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
@Setting(settingPath = "/elasticsearch/domaine-settings.json")
@Table(name = "domaines_juridiques")
public class DomainesJuridique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nom", nullable = false, length = 200)
    private String nom;

    @Lob
    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "parent_id")
    private DomainesJuridique parent;

    @Column(name = "code_domaine", length = 20)
    private String codeDomaine;

    @Column(name = "icone", length = 100)
    private String icone;

    @ColumnDefault("0")
    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

}