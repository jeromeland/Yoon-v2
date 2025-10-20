



package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "historique_recherches")
public class HistoriqueRecherch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Lob
    @Column(name = "termes_recherche")
    private String termesRecherche;

    @Lob
    @Column(name = "filtres_appliques")
    private String filtresAppliques;

    @Column(name = "nombre_resultats")
    private Integer nombreResultats;

    @Column(name = "temps_execution_ms")
    private Integer tempsExecutionMs;

    @ColumnDefault("current_timestamp()")

    @Column(name = "date_recherche", nullable = false)
    private Instant dateRecherche;

    @Column(name = "adresse_ip", length = 45)
    private String adresseIp;

    @Lob
    @Column(name = "user_agent")
    private String userAgent;

}





