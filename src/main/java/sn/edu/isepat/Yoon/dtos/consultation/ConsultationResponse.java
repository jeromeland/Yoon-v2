package sn.edu.isepat.Yoon.dtos.consultation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.enums.StatutConsultation;
import sn.edu.isepat.Yoon.enums.StatutPaiement;
import sn.edu.isepat.Yoon.enums.TypeConsultation;

import java.math.BigDecimal;
import java.time.Instant;

// ============= ConsultationResponse =============
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultationResponse {
    private Long id;
    private String sujet;
    private String description;
    private String domaineJuridique;
    private StatutConsultation statut;
    private TypeConsultation typeConsultation;

    // Dates
    private Instant dateDemande;
    private Instant dateAcceptation;
    private Instant dateRendezVous;
    private Instant dateDebutReelle;
    private Instant dateFinReelle;

    // Durée
    private Integer dureePrevueMinutes;
    private Integer dureeReelleMinutes;

    // Paiement
    private BigDecimal montant;
    private String devise;
    private StatutPaiement statutPaiement;

    // Participants
    private UtilisateurSimpleResponse citoyen;
    private ExpertSimpleResponse expert;

    // Informations connexion
    private String salleChatId;
    private String lienVisio;

    // Métadonnées
    private Boolean urgente;
    private Boolean confidentielle;
    private Integer nombreMessages;
    private Integer nombreDocuments;

    // Notes
    private String notesExpert;
    private String notesCitoyen;
    private String recommandations;

    // Évaluation
    private EvaluationSimpleResponse evaluation;
}
