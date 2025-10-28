package sn.edu.isepat.Yoon.dtos.consultation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// ============= AnnulerConsultationRequest =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AnnulerConsultationRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    @NotBlank(message = "Le motif d'annulation est obligatoire")
    @Size(max = 1000, message = "Le motif ne peut pas dépasser 1000 caractères")
    private String motifAnnulation;
}
