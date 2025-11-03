package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.consultation.*;
import sn.edu.isepat.Yoon.dtos.consultation.ConsultationListResponse;
import sn.edu.isepat.Yoon.dtos.consultation.ConsultationResponse;
import sn.edu.isepat.Yoon.dtos.consultation.ExpertSimpleResponse;
import sn.edu.isepat.Yoon.dtos.consultation.UtilisateurSimpleResponse;
import sn.edu.isepat.Yoon.entities.*;
import sn.edu.isepat.Yoon.enums.*;
import sn.edu.isepat.Yoon.exceptions.users.BusinessException;
import sn.edu.isepat.Yoon.exceptions.users.ForbiddenException;
import sn.edu.isepat.Yoon.exceptions.users.ResourceNotFoundException;
import sn.edu.isepat.Yoon.exceptions.users.UnauthorizedException;
import sn.edu.isepat.Yoon.repositories.*;
import sn.edu.isepat.Yoon.exceptions.*;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final ExpertJuridiqueRepository expertRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final MessageRepository messageRepository;
    private final DocumentConsultationRepository documentRepository;
    private final NotificationService notificationService;

    /**
     * Créer une demande de consultation
     */
    public ConsultationResponse demanderConsultation(sn.edu.isepat.Yoon.dto.consultation.DemandeConsultationRequest request) {
        log.info("Création d'une demande de consultation pour l'expert ID: {}", request.getExpertId());

        // Récupérer le citoyen connecté
        Utilisateur citoyen = getUtilisateurConnecte();

        // Vérifier que l'expert existe et est actif
        ExpertJuridique expert = expertRepository.findById(request.getExpertId())
                .orElseThrow(() -> new ResourceNotFoundException("Expert non trouvé"));

        if (!expert.estActif()) {
            throw new BusinessException("Cet expert n'est pas disponible actuellement");
        }

        // Créer la consultation
        Consultation consultation = Consultation.builder()
                .citoyen(citoyen)
                .expert(expert)
                .sujet(request.getSujet())
                .description(request.getDescription())
                .domaineJuridique(request.getDomaineJuridique())
                .typeConsultation(request.getTypeConsultation())
                .dateRendezVous(request.getDateRendezVousSouhaitee())
                .dureePrevueMinutes(request.getDureePrevueMinutes())
                .urgente(request.getUrgente() != null ? request.getUrgente() : false)
                .notesCitoyen(request.getNotesCitoyen())
                .statut(StatutConsultation.DEMANDE)
                .build();

        consultation = consultationRepository.save(consultation);

        // Envoyer une notification à l'expert
        notificationService.envoyerNotificationNouvelleConsultation(expert, consultation);

        log.info("Consultation créée avec succès. ID: {}", consultation.getId());
        return mapToResponse(consultation);
    }

    /**
     * Accepter une consultation (par l'expert)
     */
    public ConsultationResponse accepterConsultation(AccepterConsultationRequest request) {
        log.info("Acceptation de la consultation ID: {}", request.getConsultationId());

        Utilisateur expertUser = getUtilisateurConnecte();
        Consultation consultation = getConsultationById(request.getConsultationId());

        // Vérifier que c'est bien l'expert de cette consultation
        verifierEstExpertDeConsultation(consultation, expertUser);

        // Accepter la consultation
        consultation.accepter();
        consultation.setDateRendezVous(request.getDateRendezVous());
        consultation.setDureePrevueMinutes(request.getDureePrevueMinutes());
        consultation.setMontant(request.getMontant());
        consultation.setDevise("XOF");
        consultation.setNotesExpert(request.getNotesExpert());

        // Changer le statut vers EN_ATTENTE_PAIEMENT si montant > 0
        if (request.getMontant().compareTo(BigDecimal.ZERO) > 0) {
            consultation.marquerEnAttentePaiement();
        } else {
            consultation.confirmerPaiement(); // Pas de paiement nécessaire
        }

        consultation = consultationRepository.save(consultation);

        // Notifier le citoyen
        notificationService.envoyerNotificationConsultationAcceptee(consultation);

        log.info("Consultation acceptée avec succès. ID: {}", consultation.getId());
        return mapToResponse(consultation);
    }

    /**
     * Refuser une consultation (par l'expert)
     */
    public ConsultationResponse refuserConsultation(RefuserConsultationRequest request) {
        log.info("Refus de la consultation ID: {}", request.getConsultationId());

        Utilisateur expertUser = getUtilisateurConnecte();
        Consultation consultation = getConsultationById(request.getConsultationId());

        verifierEstExpertDeConsultation(consultation, expertUser);

        consultation.refuser();
        consultation.setMotifAnnulation(request.getMotifRefus());
        consultation = consultationRepository.save(consultation);

        // Notifier le citoyen
        notificationService.envoyerNotificationConsultationRefusee(consultation);

        log.info("Consultation refusée. ID: {}", consultation.getId());
        return mapToResponse(consultation);
    }

    /**
     * Annuler une consultation
     */
    public ConsultationResponse annulerConsultation(AnnulerConsultationRequest request) {
        log.info("Annulation de la consultation ID: {}", request.getConsultationId());

        Utilisateur utilisateur = getUtilisateurConnecte();
        Consultation consultation = getConsultationById(request.getConsultationId());

        if (!consultation.peutEtreAnnulee()) {
            throw new BusinessException("Cette consultation ne peut plus être annulée");
        }

        // Vérifier qui annule
        if (consultation.getCitoyen().getId().equals(utilisateur.getId())) {
            consultation.annulerParCitoyen(request.getMotifAnnulation());
            notificationService.envoyerNotificationAnnulationParCitoyen(consultation);
        } else if (consultation.getExpert().getUtilisateur().getId().equals(utilisateur.getId())) {
            consultation.annulerParExpert(request.getMotifAnnulation());
            notificationService.envoyerNotificationAnnulationParExpert(consultation);
        } else {
            throw new ForbiddenException("Vous n'êtes pas autorisé à annuler cette consultation");
        }

        consultation = consultationRepository.save(consultation);

        log.info("Consultation annulée. ID: {}", consultation.getId());
        return mapToResponse(consultation);
    }

    /**
     * Démarrer une consultation
     */
    public ConsultationResponse demarrerConsultation(Long consultationId) {
        log.info("Démarrage de la consultation ID: {}", consultationId);

        Consultation consultation = getConsultationById(consultationId);
        Utilisateur utilisateur = getUtilisateurConnecte();

        // Vérifier que l'utilisateur est participant
        verifierEstParticipant(consultation, utilisateur);

        if (!consultation.peutCommencer()) {
            throw new BusinessException("La consultation ne peut pas encore commencer");
        }

        consultation.demarrer();
        consultation = consultationRepository.save(consultation);

        // Notifier l'autre participant
        notificationService.envoyerNotificationConsultationDemarree(consultation);

        log.info("Consultation démarrée. ID: {}", consultation.getId());
        return mapToResponse(consultation);
    }

    /**
     * Terminer une consultation
     */
    public ConsultationResponse terminerConsultation(TerminerConsultationRequest request) {
        log.info("Fin de la consultation ID: {}", request.getConsultationId());

        Consultation consultation = getConsultationById(request.getConsultationId());
        Utilisateur expertUser = getUtilisateurConnecte();

        verifierEstExpertDeConsultation(consultation, expertUser);

        consultation.terminer();
        consultation.setNotesExpert(request.getNotesExpert());
        consultation.setRecommandations(request.getRecommandations());

        consultation = consultationRepository.save(consultation);

        // Incrémenter le compteur de consultations de l'expert
        ExpertJuridique expert = consultation.getExpert();
        expert.incrementerConsultations();
        expertRepository.save(expert);

        // Notifier le citoyen
        notificationService.envoyerNotificationConsultationTerminee(consultation);

        log.info("Consultation terminée. ID: {}", consultation.getId());
        return mapToResponse(consultation);
    }

    /**
     * Récupérer une consultation par ID
     */
    @Transactional(readOnly = true)
    public ConsultationResponse getConsultation(Long id) {
        Consultation consultation = getConsultationById(id);
        Utilisateur utilisateur = getUtilisateurConnecte();

        verifierEstParticipant(consultation, utilisateur);

        return mapToResponse(consultation);
    }

    /**
     * Lister les consultations d'un citoyen
     */
    @Transactional(readOnly = true)
    public Page<ConsultationListResponse> getMesConsultations(Pageable pageable) {
        Utilisateur citoyen = getUtilisateurConnecte();
        Page<Consultation> consultations = consultationRepository.findByCitoyenId(citoyen.getId(), pageable);
        return consultations.map(this::mapToListResponse);
    }

    /**
     * Lister les consultations d'un expert
     */
    @Transactional(readOnly = true)
    public Page<ConsultationListResponse> getConsultationsExpert(Pageable pageable) {
        Utilisateur expertUser = getUtilisateurConnecte();
        ExpertJuridique expert = expertRepository.findByUtilisateurId(expertUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Profil expert non trouvé"));

        Page<Consultation> consultations = consultationRepository.findByExpertId(expert.getId(), pageable);
        return consultations.map(this::mapToListResponse);
    }

    /**
     * Lister les demandes en attente pour un expert
     */
    @Transactional(readOnly = true)
    public List<ConsultationListResponse> getDemandesEnAttente() {
        Utilisateur expertUser = getUtilisateurConnecte();
        ExpertJuridique expert = expertRepository.findByUtilisateurId(expertUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Profil expert non trouvé"));

        List<Consultation> consultations = consultationRepository.findDemandesEnAttenteByExpert(expert.getId());
        return consultations.stream()
                .map(this::mapToListResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lister les consultations à venir
     */
    @Transactional(readOnly = true)
    public List<ConsultationListResponse> getConsultationsAVenir() {
        Utilisateur utilisateur = getUtilisateurConnecte();
        List<Consultation> consultations;

        if (utilisateur.getTypeUtilisateur() == TypeUtilisateur.EXPERTJURIDIQUE) {
            ExpertJuridique expert = expertRepository.findByUtilisateurId(utilisateur.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Profil expert non trouvé"));
            consultations = consultationRepository.findConsultationsAVenirByExpert(expert.getId(), Instant.now());
        } else {
            consultations = consultationRepository.findConsultationsAVenirByCitoyen(utilisateur.getId(), Instant.now());
        }

        return consultations.stream()
                .map(this::mapToListResponse)
                .collect(Collectors.toList());
    }

    /**
     * Historique des consultations
     */
    @Transactional(readOnly = true)
    public Page<ConsultationListResponse> getHistorique(Pageable pageable) {
        Utilisateur utilisateur = getUtilisateurConnecte();
        Page<Consultation> consultations;

        if (utilisateur.getTypeUtilisateur() == TypeUtilisateur.EXPERTJURIDIQUE) {
            ExpertJuridique expert = expertRepository.findByUtilisateurId(utilisateur.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Profil expert non trouvé"));
            consultations = consultationRepository.findHistoriqueByExpert(expert.getId(), pageable);
        } else {
            consultations = consultationRepository.findHistoriqueByCitoyen(utilisateur.getId(), pageable);
        }

        return consultations.map(this::mapToListResponse);
    }

    // ========== Méthodes utilitaires ==========

    private Consultation getConsultationById(Long id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));
    }

    private Utilisateur getUtilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Utilisateur non authentifié"));
    }

    private void verifierEstParticipant(Consultation consultation, Utilisateur utilisateur) {
        boolean estCitoyen = consultation.getCitoyen().getId().equals(utilisateur.getId());
        boolean estExpert = consultation.getExpert().getUtilisateur().getId().equals(utilisateur.getId());

        if (!estCitoyen && !estExpert) {
            throw new ForbiddenException("Vous n'avez pas accès à cette consultation");
        }
    }

    private void verifierEstExpertDeConsultation(Consultation consultation, Utilisateur expertUser) {
        if (!consultation.getExpert().getUtilisateur().getId().equals(expertUser.getId())) {
            throw new ForbiddenException("Vous n'êtes pas l'expert de cette consultation");
        }
    }

    private ConsultationResponse mapToResponse(Consultation consultation) {
        Long nombreMessages = messageRepository.countByConsultationIdAndSupprime(
                consultation.getId(), false
        );
        Long nombreDocuments = documentRepository.countByConsultationIdAndSupprime(
                consultation.getId(), false
        );

        return ConsultationResponse.builder()
                .id(consultation.getId())
                .sujet(consultation.getSujet())
                .description(consultation.getDescription())
                .domaineJuridique(consultation.getDomaineJuridique())
                .statut(consultation.getStatut())
                .typeConsultation(consultation.getTypeConsultation())
                .dateDemande(consultation.getDateDemande())
                .dateAcceptation(consultation.getDateAcceptation())
                .dateRendezVous(consultation.getDateRendezVous())
                .dateDebutReelle(consultation.getDateDebutReelle())
                .dateFinReelle(consultation.getDateFinReelle())
                .dureePrevueMinutes(consultation.getDureePrevueMinutes())
                .dureeReelleMinutes(consultation.getDureeReelleMinutes())
                .montant(consultation.getMontant())
                .devise(consultation.getDevise())
                .statutPaiement(consultation.getPaiement() != null ?
                        consultation.getPaiement().getStatut() : null)
                .citoyen(mapUtilisateurToSimpleResponse(consultation.getCitoyen()))
                .expert(mapExpertToSimpleResponse(consultation.getExpert()))
                .salleChatId(consultation.getSalleChatId())
                .lienVisio(consultation.getLienVisio())
                .urgente(consultation.getUrgente())
                .confidentielle(consultation.getConfidentielle())
                .nombreMessages(nombreMessages.intValue())
                .nombreDocuments(nombreDocuments.intValue())
                .notesExpert(consultation.getNotesExpert())
                .notesCitoyen(consultation.getNotesCitoyen())
                .recommandations(consultation.getRecommandations())
                .build();
    }

    private ConsultationListResponse mapToListResponse(Consultation consultation) {
        Utilisateur utilisateur = getUtilisateurConnecte();
        Long messagesNonLus = messageRepository.countMessagesNonLusByConsultation(
                consultation.getId(), utilisateur.getId()
        );

        return ConsultationListResponse.builder()
                .id(consultation.getId())
                .sujet(consultation.getSujet())
                .statut(consultation.getStatut())
                .typeConsultation(consultation.getTypeConsultation())
                .dateDemande(consultation.getDateDemande())
                .dateRendezVous(consultation.getDateRendezVous())
                .montant(consultation.getMontant())
                .devise(consultation.getDevise())
                .citoyen(mapUtilisateurToSimpleResponse(consultation.getCitoyen()))
                .expert(mapExpertToSimpleResponse(consultation.getExpert()))
                .urgente(consultation.getUrgente())
                .nombreMessagesNonLus(messagesNonLus.intValue())
                .build();
    }

    private UtilisateurSimpleResponse mapUtilisateurToSimpleResponse(Utilisateur user) {
        return UtilisateurSimpleResponse.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .photoProfil(user.getPhotoProfil())
                .build();
    }

    private ExpertSimpleResponse mapExpertToSimpleResponse(ExpertJuridique expert) {
        return ExpertSimpleResponse.builder()
                .id(expert.getId())
                .utilisateur(mapUtilisateurToSimpleResponse(expert.getUtilisateur()))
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
