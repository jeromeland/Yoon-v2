package sn.edu.isepat.Yoon.dtos.consultation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// ============= RefuserConsultationRequest =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefuserConsultationRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    @NotBlank(message = "Le motif de refus est obligatoire")
    @Size(max = 1000, message = "Le motif ne peut pas dépasser 1000 caractères")
    private String motifRefus;
}
