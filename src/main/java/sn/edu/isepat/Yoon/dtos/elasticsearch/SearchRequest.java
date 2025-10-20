package sn.edu.isepat.Yoon.dtos.elasticsearch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest {

    @Size(min = 1, max = 500, message = "La requête doit contenir entre 1 et 500 caractères")
    private String query;

    @Min(value = 0, message = "Le niveau minimum ne peut pas être négatif")
    private Integer minNiveau;

    @Min(value = 0, message = "Le niveau maximum ne peut pas être négatif")
    private Integer maxNiveau;

    @Min(value = 0, message = "Le score minimum ne peut pas être négatif")
    private Float minScore;

    private List<String> motsCles;

    private String cheminHierarchique;

    private String domaineJuridique;

    private Boolean highlightingEnabled = false;

    private Integer fragmentSize = 150;

    private Integer numberOfFragments = 3;
}

