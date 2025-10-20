package sn.edu.isepat.Yoon.dtos.expert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

// DTO pour l'affichage en liste (version simplifiée)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpertJuridiqueListDTO {
    private Long id;
    private String nomComplet;
    private String numeroBarreau;
    private Set<String> specialites;
    private Integer experienceAnnees;
    private Integer tarifConsultation;
    private String devise;
    private String cabinetNom;
    private String ville;
    private BigDecimal evaluationMoyenne;
    private Integer nombreEvaluations;
    private Boolean certifie;
    private String photoProfil;
    private Boolean actif;
}