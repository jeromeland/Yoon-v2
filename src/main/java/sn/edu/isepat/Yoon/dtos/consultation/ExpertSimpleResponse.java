package sn.edu.isepat.Yoon.dtos.consultation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

// ============= ExpertSimpleResponse =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExpertSimpleResponse {
    private Long id;
    private UtilisateurSimpleResponse utilisateur;
    private String numeroBarreau;
    private java.util.List<String> specialites;
    private Integer experienceAnnees;
    private BigDecimal evaluationMoyenne;
    private Integer nombreEvaluations;
    private Boolean certifie;

}
