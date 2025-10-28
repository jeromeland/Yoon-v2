package sn.edu.isepat.Yoon.dtos.consultation;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// ============= EVALUATION DTOs =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EvaluerConsultationRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    @NotNull(message = "La note est obligatoire")
    @DecimalMin(value = "1.0", message = "La note minimale est 1.0")
    @DecimalMax(value = "5.0", message = "La note maximale est 5.0")
    private BigDecimal note;

    @Size(max = 2000, message = "Le commentaire ne peut pas dépasser 2000 caractères")
    private String commentaire;

    @Min(value = 1, message = "La note de ponctualité doit être entre 1 et 5")
    @Max(value = 5, message = "La note de ponctualité doit être entre 1 et 5")
    private Integer ponctualite;

    @Min(value = 1, message = "La note de compétence doit être entre 1 et 5")
    @Max(value = 5, message = "La note de compétence doit être entre 1 et 5")
    private Integer competence;

    @Min(value = 1, message = "La note de communication doit être entre 1 et 5")
    @Max(value = 5, message = "La note de communication doit être entre 1 et 5")
    private Integer communication;

    @Min(value = 1, message = "La note de professionnalisme doit être entre 1 et 5")
    @Max(value = 5, message = "La note de professionnalisme doit être entre 1 et 5")
    private Integer professionnalisme;
}
