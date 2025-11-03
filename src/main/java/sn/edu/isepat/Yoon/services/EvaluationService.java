package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.consultation.EvaluerConsultationRequest;
import sn.edu.isepat.Yoon.dtos.consultation.ExpertSimpleResponse;
import sn.edu.isepat.Yoon.dtos.consultation.UtilisateurSimpleResponse;
import sn.edu.isepat.Yoon.dtos.message.EvaluationResponse;
import sn.edu.isepat.Yoon.dtos.paiement.PaiementResponse;
import sn.edu.isepat.Yoon.entities.*;
import sn.edu.isepat.Yoon.enums.*;
import sn.edu.isepat.Yoon.exceptions.users.BusinessException;
import sn.edu.isepat.Yoon.exceptions.users.ForbiddenException;
import sn.edu.isepat.Yoon.exceptions.users.ResourceNotFoundException;
import sn.edu.isepat.Yoon.exceptions.users.UnauthorizedException;
import sn.edu.isepat.Yoon.repositories.*;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

import java.util.stream.Collectors;

// ============= EvaluationService =============
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final ConsultationRepository consultationRepository;
    private final ExpertJuridiqueRepository expertRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;

    /**
     * Évaluer une consultation
     */
    public EvaluationResponse evaluerConsultation(EvaluerConsultationRequest request) {
        log.info("Évaluation de la consultation ID: {}", request.getConsultationId());

        Utilisateur evaluateur = getUtilisateurConnecte();
        Consultation consultation = consultationRepository.findById(request.getConsultationId())
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));

        // Vérifier que l'utilisateur est le citoyen de cette consultation
        if (!consultation.getCitoyen().getId().equals(evaluateur.getId())) {
            throw new ForbiddenException("Seul le citoyen peut évaluer la consultation");
        }

        // Vérifier que la consultation est terminée
        if (consultation.getStatut() != StatutConsultation.TERMINEE) {
            throw new BusinessException("Seule une consultation terminée peut être évaluée");
        }

        // Vérifier qu'il n'y a pas déjà une évaluation
        if (evaluationRepository.findByConsultationId(consultation.getId()).isPresent()) {
            throw new BusinessException("Cette consultation a déjà été évaluée");
        }

        // Créer l'évaluation
        Evaluation evaluation = Evaluation.builder()
                .consultation(consultation)
                .expert(consultation.getExpert())
                .evaluateur(evaluateur)
                .note(request.getNote())
                .commentaire(request.getCommentaire())
                .ponctualite(request.getPonctualite())
                .competence(request.getCompetence())
                .communication(request.getCommunication())
                .professionnalisme(request.getProfessionnalisme())
                .build();

        evaluation = evaluationRepository.save(evaluation);

        // Mettre à jour la note de l'expert
        ExpertJuridique expert = consultation.getExpert();
        expert.mettreAJourEvaluation(request.getNote());
        expertRepository.save(expert);

        // Mettre à jour le statut de la consultation
        consultation.evaluer(evaluation);
        consultationRepository.save(consultation);

        // Notifier l'expert
        notificationService.envoyerNotificationNouvelleEvaluation(expert, evaluation);

        log.info("Évaluation créée avec succès. ID: {}", evaluation.getId());
        return mapToResponse(evaluation);
    }

    /**
     * Récupérer les évaluations d'un expert
     */
    @Transactional(readOnly = true)
    public Page<EvaluationResponse> getEvaluationsExpert(Long expertId, Pageable pageable) {
        Page<Evaluation> evaluations = evaluationRepository
                .findByExpertIdAndVisibleOrderByDateEvaluationDesc(expertId, true, pageable);

        return evaluations.map(this::mapToResponse);
    }

    /**
     * Récupérer l'évaluation d'une consultation
     */
    @Transactional(readOnly = true)
    public EvaluationResponse getEvaluationConsultation(Long consultationId) {
        Evaluation evaluation = evaluationRepository.findByConsultationId(consultationId)
                .orElseThrow(() -> new ResourceNotFoundException("Évaluation non trouvée"));

        return mapToResponse(evaluation);
    }

    /**
     * Signaler une évaluation (modération)
     */
    public void signalerEvaluation(Long evaluationId, String motif) {
        Evaluation evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new ResourceNotFoundException("Évaluation non trouvée"));

        evaluation.signaler(motif);
        evaluationRepository.save(evaluation);

        log.info("Évaluation signalée. ID: {}", evaluationId);
    }

    // ========== Méthodes utilitaires ==========

    private Utilisateur getUtilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Utilisateur non authentifié"));
    }

    private EvaluationResponse mapToResponse(Evaluation evaluation) {
        return EvaluationResponse.builder()
                .id(evaluation.getId())
                .consultationId(evaluation.getConsultation().getId())
                .expert(mapExpertToSimple(evaluation.getExpert()))
                .evaluateur(mapUtilisateurToSimple(evaluation.getEvaluateur()))
                .note(evaluation.getNote())
                .commentaire(evaluation.getCommentaire())
                .ponctualite(evaluation.getPonctualite())
                .competence(evaluation.getCompetence())
                .communication(evaluation.getCommunication())
                .professionnalisme(evaluation.getProfessionnalisme())
                .noteMoyenne(evaluation.getNoteMoyenne())
                .dateEvaluation(evaluation.getDateEvaluation())
                .visible(evaluation.getVisible())
                .build();
    }

    private UtilisateurSimpleResponse mapUtilisateurToSimple(Utilisateur user) {
        return UtilisateurSimpleResponse.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .photoProfil(user.getPhotoProfil())
                .build();
    }

    private ExpertSimpleResponse mapExpertToSimple(ExpertJuridique expert) {
        return ExpertSimpleResponse.builder()
                .id(expert.getId())
                .utilisateur(mapUtilisateurToSimple(expert.getUtilisateur()))
                .numeroBarreau(expert.getNumeroBarreau())
                .specialites(expert.getSpecialites() != null ?
                        expert.getSpecialites().stream().collect(Collectors.toList()) : null)
                .experienceAnnees(expert.getExperienceAnnees())
                .evaluationMoyenne(expert.getEvaluationMoyenne())
                .nombreEvaluations(expert.getNombreEvaluations())
                .certifie(expert.getCertifie())
                .build();
    }
}

