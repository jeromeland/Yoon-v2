package sn.edu.isepat.Yoon.dtos.expert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// DTO pour la vérification du numéro de barreau
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationBarreauDTO {
    private Long expertId;
    private String numeroBarreau;
    private Boolean valide;
    private String raisonRejet;
    private LocalDate dateVerification;
}