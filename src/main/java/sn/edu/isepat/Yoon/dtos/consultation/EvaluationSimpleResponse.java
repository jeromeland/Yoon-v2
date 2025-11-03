package sn.edu.isepat.Yoon.dtos.consultation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

// ============= EvaluationSimpleResponse =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationSimpleResponse {
    private Long id;
    private BigDecimal note;
    private String commentaire;
    private Instant dateEvaluation;
}
