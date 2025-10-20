package sn.edu.isepat.Yoon.dtos.expert;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
public class ExpertJuridiqueSearchDTO {

    @Min(0)
    private Integer page = 0;

    @Min(1)
    @Max(100)
    private Integer taille = 10;

    private String triPar = "id";  // Default sort field

    private String ordre = "DESC";  // Default sort direction

    private Boolean actifUniquement = true;

    private Boolean certifieUniquement = false;

    private String recherche;
    private String specialite;
    private String ville;
    private String langue;
    private Double tarifMin;
    private Double tarifMax;
    private Integer experienceMin;
    private Double evaluationMin;

    // Add safe getters that ensure non-null values
    public String getTriPar() {
        return (triPar != null && !triPar.trim().isEmpty()) ? triPar.trim() : "id";
    }

    public String getOrdre() {
        return (ordre != null && !ordre.trim().isEmpty()) ? ordre.trim() : "DESC";
    }

    public Boolean getActifUniquement() {
        return actifUniquement != null ? actifUniquement : true;
    }

    public Boolean getCertifieUniquement() {
        return certifieUniquement != null ? certifieUniquement : false;
    }

    public int getPage() {
        return page != null ? page : 0;
    }

    public int getTaille() {
        return taille != null && taille > 0 ? taille : 20;
    }
}