package sn.edu.isepat.Yoon.services.paiement;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.paiement.CallbackPaiementRequest;
import sn.edu.isepat.Yoon.dtos.paiement.ConfirmerPaiementRequest;
import sn.edu.isepat.Yoon.dtos.paiement.InitierPaiementRequest;
import sn.edu.isepat.Yoon.dtos.paiement.PaiementResponse;
import sn.edu.isepat.Yoon.entities.Consultation;
import sn.edu.isepat.Yoon.entities.Paiement;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.enums.StatutConsultation;
import sn.edu.isepat.Yoon.enums.StatutPaiement;
import sn.edu.isepat.Yoon.exceptions.ResourceNotFoundException;
import sn.edu.isepat.Yoon.exceptions.users.BusinessException;
import sn.edu.isepat.Yoon.exceptions.users.ForbiddenException;
import sn.edu.isepat.Yoon.repositories.ConsultationRepository;
import sn.edu.isepat.Yoon.repositories.PaiementRepository;
import sn.edu.isepat.Yoon.repositories.UtilisateurRepository;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

import java.math.BigDecimal;

// ============= PaiementService =============
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final ConsultationRepository consultationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final WavePaymentService wavePaymentService;
    private final OrangeMoneyService orangeMoneyService;
    private final NotificationService notificationService;

    /**
     * Initier un paiement
     */
    public PaiementResponse initierPaiement(InitierPaiementRequest request) {
        log.info("Initiation d'un paiement pour la consultation ID: {}", request.getConsultationId());

        Utilisateur citoyen = getUtilisateurConnecte();
        Consultation consultation = consultationRepository.findById(request.getConsultationId())
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));

        // Vérifier que l'utilisateur est le citoyen
        if (!consultation.getCitoyen().getId().equals(citoyen.getId())) {
            throw new ForbiddenException("Seul le citoyen peut effectuer le paiement");
        }

        // Vérifier que le statut permet le paiement
        if (consultation.getStatut() != StatutConsultation.EN_ATTENTE_PAIEMENT) {
            throw new BusinessException("Cette consultation n'est pas en attente de paiement");
        }

        // Vérifier qu'il n'y a pas déjà un paiement en cours
        paiementRepository.findByConsultationId(consultation.getId())
                .ifPresent(p -> {
                    if (!p.getStatut().estFinal()) {
                        throw new BusinessException("Un paiement est déjà en cours pour cette consultation");
                    }
                });

        // Calculer les frais (exemple 2% de frais)
        BigDecimal frais = consultation.getMontant().multiply(BigDecimal.valueOf(0.02));
        BigDecimal montantNet = consultation.getMontant().subtract(frais);

        // Créer le paiement
        Paiement paiement = Paiement.builder()
                .consultation(consultation)
                .montant(consultation.getMontant())
                .devise(consultation.getDevise())
                .modePaiement(request.getModePaiement())
                .numeroPaiement(request.getNumeroPaiement())
                .fraisTransaction(frais)
                .montantNet(montantNet)
                .statut(StatutPaiement.EN_ATTENTE)
                .build();

        paiement = paiementRepository.save(paiement);

        // Initier le paiement selon le mode choisi
        try {
            String referenceExterne = initierPaiementExterne(paiement, request);
            paiement.setReferenceExterne(referenceExterne);
            paiement.initier();
            paiement = paiementRepository.save(paiement);

            log.info("Paiement initié avec succès. ID: {}, Référence: {}",
                    paiement.getId(), referenceExterne);
        } catch (Exception e) {
            log.error("Erreur lors de l'initiation du paiement", e);
            paiement.echouer("Erreur lors de l'initiation: " + e.getMessage());
            paiementRepository.save(paiement);
            throw new BusinessException("Erreur lors de l'initiation du paiement: " + e.getMessage());
        }

        return mapToResponse(paiement);
    }

    /**
     * Confirmer un paiement (callback depuis le prestataire)
     */
    public PaiementResponse confirmerPaiement(ConfirmerPaiementRequest request) {
        log.info("Confirmation du paiement. Transaction ID: {}", request.getTransactionId());

        Paiement paiement = paiementRepository.findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé"));

        if (paiement.getStatut().estFinal()) {
            log.warn("Tentative de confirmation d'un paiement déjà finalisé. ID: {}", paiement.getId());
            return mapToResponse(paiement);
        }

        paiement.confirmer();
        paiement = paiementRepository.save(paiement);

        // Mettre à jour le statut de la consultation
        Consultation consultation = paiement.getConsultation();
        consultation.confirmerPaiement();
        consultationRepository.save(consultation);

        // Notifier les participants
        notificationService.envoyerNotificationPaiementConfirme(consultation);

        log.info("Paiement confirmé avec succès. ID: {}", paiement.getId());
        return mapToResponse(paiement);
    }

    /**
     * Gérer le callback des prestataires de paiement
     */
    public void traiterCallback(CallbackPaiementRequest callback) {
        log.info("Traitement du callback de paiement. Transaction: {}", callback.getTransactionId());

        Paiement paiement = paiementRepository.findByTransactionId(callback.getTransactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé"));

        switch (callback.getStatut().toUpperCase()) {
            case "SUCCESS":
            case "CONFIRMED":
                paiement.confirmer();
                Consultation consultation = paiement.getConsultation();
                consultation.confirmerPaiement();
                consultationRepository.save(consultation);
                notificationService.envoyerNotificationPaiementConfirme(consultation);
                break;

            case "FAILED":
            case "CANCELLED":
                paiement.echouer(callback.getMessage());
                notificationService.envoyerNotificationPaiementEchoue(
                        paiement.getConsultation(), callback.getMessage());
                break;

            default:
                log.warn("Statut de callback inconnu: {}", callback.getStatut());
        }

        paiementRepository.save(paiement);
    }

    /**
     * Récupérer le paiement d'une consultation
     */
    @Transactional(readOnly = true)
    public PaiementResponse getPaiement(Long consultationId) {
        Paiement paiement = paiementRepository.findByConsultationId(consultationId)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé"));

        return mapToResponse(paiement);
    }

    /**
     * Annuler un paiement
     */
    public void annulerPaiement(Long paiementId) {
        Paiement paiement = paiementRepository.findById(paiementId)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé"));

        if (!paiement.peutEtreAnnule()) {
            throw new BusinessException("Ce paiement ne peut pas être annulé");
        }

        paiement.annuler();
        paiementRepository.save(paiement);

        log.info("Paiement annulé. ID: {}", paiementId);
    }

    // ========== Méthodes privées ==========

    private String initierPaiementExterne(Paiement paiement, InitierPaiementRequest request) {
        switch (request.getModePaiement()) {
            case WAVE:
                return wavePaymentService.initierPaiement(
                        paiement.getTransactionId(),
                        paiement.getMontant(),
                        request.getNumeroPaiement()
                );

            case ORANGE_MONEY:
                return orangeMoneyService.initierPaiement(
                        paiement.getTransactionId(),
                        paiement.getMontant(),
                        request.getNumeroPaiement()
                );

            default:
                throw new BusinessException("Mode de paiement non supporté: " + request.getModePaiement());
        }
    }

    private Utilisateur getUtilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Utilisateur non authentifié"));
    }

    private PaiementResponse mapToResponse(Paiement paiement) {
        return PaiementResponse.builder()
                .id(paiement.getId())
                .consultationId(paiement.getConsultation().getId())
                .montant(paiement.getMontant())
                .devise(paiement.getDevise())
                .modePaiement(paiement.getModePaiement())
                .statut(paiement.getStatut())
                .transactionId(paiement.getTransactionId())
                .referenceExterne(paiement.getReferenceExterne())
                .numeroPaiement(paiement.getNumeroPaiement())
                .datePaiement(paiement.getDatePaiement())
                .dateConfirmation(paiement.getDateConfirmation())
                .fraisTransaction(paiement.getFraisTransaction())
                .montantNet(paiement.getMontantNet())
                .messageErreur(paiement.getMessageErreur())
                .build();
    }
}
