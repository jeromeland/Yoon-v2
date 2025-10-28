package sn.edu.isepat.Yoon.dtos.paiement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.enums.ModePaiement;

// ============= PAIEMENT DTOs =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InitierPaiementRequest {
    @NotNull(message = "L'ID de la consultation est obligatoire")
    private Long consultationId;

    @NotNull(message = "Le mode de paiement est obligatoire")
    private ModePaiement modePaiement;

    @NotBlank(message = "Le numéro de paiement est obligatoire")
    @Pattern(regexp = "^(\\+221|00221)?[0-9]{9}$",
            message = "Numéro de téléphone invalide (format: +221XXXXXXXXX)")
    private String numeroPaiement;
}
