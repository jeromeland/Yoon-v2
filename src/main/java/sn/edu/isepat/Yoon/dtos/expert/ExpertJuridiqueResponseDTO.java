package sn.edu.isepat.Yoon.dtos.expert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

// DTO pour la réponse après enregistrement
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpertJuridiqueResponseDTO {
    private Long id;
    private Long utilisateurId;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private String numeroBarreau;
    private Integer numeroCni;
    private Set<String> specialites;
    private Integer experienceAnnees;
    private Integer tarifConsultation;
    private String devise;
    private String disponibilite;
    private String bio;
    private String cabinetNom;
    private String cabinetAdresse;
    private String cabinetTelephone;
    private String cabinetEmail;
    private Set<String> languesParlees;
    private BigDecimal evaluationMoyenne;
    private Integer nombreEvaluations;
    private Integer nombreConsultations;
    private Boolean certifie;
    private LocalDate dateCertification;
    private String statutVerificationBarreau;
    private LocalDate dateVerificationBarreau;
    private String photoProfil;
    private Boolean actif;
}