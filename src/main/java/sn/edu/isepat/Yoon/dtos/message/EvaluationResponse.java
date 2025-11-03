package sn.edu.isepat.Yoon.dtos.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.dtos.consultation.ExpertSimpleResponse;
import sn.edu.isepat.Yoon.dtos.consultation.UtilisateurSimpleResponse;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationResponse {
    private Long id;
    private Long consultationId;
    private ExpertSimpleResponse expert;
    private UtilisateurSimpleResponse evaluateur;
    private BigDecimal note;
    private String commentaire;
    private Integer ponctualite;
    private Integer competence;
    private Integer communication;
    private Integer professionnalisme;
    private BigDecimal noteMoyenne;
    private Instant dateEvaluation;
    private Boolean visible;
}


