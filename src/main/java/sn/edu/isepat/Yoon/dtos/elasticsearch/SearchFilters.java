package sn.edu.isepat.Yoon.dtos.elasticsearch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchFilters {

    private List<String> domaines;

    private List<Integer> niveaux;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private List<String> motsClesInclus;

    private List<String> motsClesExclus;

    private Boolean avecContenu;

    private Boolean avecAnnotations;

    private String typeDocument;

    private Integer longueurMinimale;

    private Integer longueurMaximale;
}
