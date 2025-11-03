package sn.edu.isepat.Yoon.dtos.paiement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CallbackPaiementRequest {
    private String transactionId;
    private String referenceExterne;
    private String statut;
    private BigDecimal montant;
    private String message;

}
