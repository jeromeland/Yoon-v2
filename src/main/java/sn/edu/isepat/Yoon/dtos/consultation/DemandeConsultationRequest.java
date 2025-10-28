package sn.edu.isepat.Yoon.dto.consultation;

import jakarta.validation.constraints.*;
import lombok.*;
import sn.edu.isepat.Yoon.enums.*;

import java.time.Instant;

// ============= DemandeConsultationRequest =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DemandeConsultationRequest {

    @NotNull(message = "L'ID de l'expert est obligatoire")
    private Long expertId;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 500, message = "Le sujet ne peut pas dépasser 500 caractères")
    private String sujet;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 5000, message = "La description ne peut pas dépasser 5000 caractères")
    private String description;

    @Size(max = 100, message = "Le domaine juridique ne peut pas dépasser 100 caractères")
    private String domaineJuridique;

    @NotNull(message = "Le type de consultation est obligatoire")
    private TypeConsultation typeConsultation;

    private Instant dateRendezVousSouhaitee;

    private Integer dureePrevueMinutes;

    private Boolean urgente;

    private String notesCitoyen;
}

