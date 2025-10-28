package sn.edu.isepat.Yoon.dtos.consultation;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

// ============= AccepterConsultationRequest =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccepterConsultationRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    @NotNull(message = "La date de rendez-vous est obligatoire")
    @Future(message = "La date de rendez-vous doit être dans le futur")
    private Instant dateRendezVous;

    @Min(value = 15, message = "La durée minimale est de 15 minutes")
    @Max(value = 480, message = "La durée maximale est de 8 heures")
    private Integer dureePrevueMinutes;

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant doit être positif")
    private BigDecimal montant;

    private String notesExpert;
}
