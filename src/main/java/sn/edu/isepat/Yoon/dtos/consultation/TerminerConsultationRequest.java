package sn.edu.isepat.Yoon.dtos.consultation;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// ============= TerminerConsultationRequest =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TerminerConsultationRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    private String notesExpert;
    private String recommandations;
}
