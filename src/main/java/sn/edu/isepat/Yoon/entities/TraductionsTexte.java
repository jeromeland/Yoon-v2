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
@Table(name = "traductions_textes")
public class TraductionsTexte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "texte_juridique_id", nullable = false)
    private TextesJuridique texteJuridique;

    @Lob
    @Column(name = "langue",length = 10, nullable = false)
    private String langue;

    @Column(name = "titre_traduit", length = 500)
    private String titreTraduit;

    @Lob
    @Column(name = "contenu_traduit")
    private String contenuTraduit;

    @ColumnDefault("current_timestamp()")
    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

}