package sn.edu.isepat.Yoon.dtos.paiement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.enums.ModePaiement;
import sn.edu.isepat.Yoon.enums.StatutPaiement;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaiementResponse {
    private Long id;
    private Long consultationId;
    private BigDecimal montant;
    private String devise;
    private ModePaiement modePaiement;
    private StatutPaiement statut;
    private String transactionId;
    private String referenceExterne;
    private String numeroPaiement;
    private Instant datePaiement;
    private Instant dateConfirmation;
    private BigDecimal fraisTransaction;
    private BigDecimal montantNet;
    private String messageErreur;
}
