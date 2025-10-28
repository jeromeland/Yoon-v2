package sn.edu.isepat.Yoon.dtos.paiement;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmerPaiementRequest {
    @NotBlank(message = "L'ID de transaction est obligatoire")
    private String transactionId;

    @NotBlank(message = "La référence externe est obligatoire")
    private String referenceExterne;
}
