package sn.edu.isepat.Yoon.dtos.consultation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.enums.StatutConsultation;
import sn.edu.isepat.Yoon.enums.TypeConsultation;

import java.math.BigDecimal;
import java.time.Instant;

// ============= ConsultationListResponse =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultationListResponse {
    private Long id;
    private String sujet;
    private StatutConsultation statut;
    private TypeConsultation typeConsultation;
    private Instant dateDemande;
    private Instant dateRendezVous;
    private BigDecimal montant;
    private String devise;
    private UtilisateurSimpleResponse citoyen;
    private ExpertSimpleResponse expert;
    private Boolean urgente;
    private Integer nombreMessagesNonLus;
}
