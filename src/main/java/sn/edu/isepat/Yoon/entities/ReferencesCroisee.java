package sn.edu.isepat.Yoon.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "references_croisees")
public class ReferencesCroisee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "texte_source_id", nullable = false)
    private TextesJuridique texteSource;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "texte_reference_id", nullable = false)
    private TextesJuridique texteReference;

    @Lob
    @Column(name = "type_reference", nullable = false)
    private String typeReference;

    @Column(name = "article_source", length = 100)
    private String articleSource;

    @Column(name = "article_reference", length = 100)
    private String articleReference;

    @Column(name = "date_reference")
    private LocalDate dateReference;

    @Lob
    @Column(name = "description")
    private String description;

}