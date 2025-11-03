package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.consultation.UtilisateurSimpleResponse;
import sn.edu.isepat.Yoon.dtos.message.EnvoyerMessageRequest;
import sn.edu.isepat.Yoon.dtos.message.MessageResponse;
import sn.edu.isepat.Yoon.entities.*;
import sn.edu.isepat.Yoon.enums.TypeMessage;
import sn.edu.isepat.Yoon.exceptions.users.ForbiddenException;
import sn.edu.isepat.Yoon.exceptions.users.ResourceNotFoundException;
import sn.edu.isepat.Yoon.exceptions.users.UnauthorizedException;
import sn.edu.isepat.Yoon.repositories.*;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

// ============= MessageService =============
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConsultationRepository consultationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    /**
     * Envoyer un message
     */
    public MessageResponse envoyerMessage(EnvoyerMessageRequest request) {
        log.info("Envoi d'un message pour la consultation ID: {}", request.getConsultationId());

        Utilisateur expediteur = getUtilisateurConnecte();
        Consultation consultation = consultationRepository.findById(request.getConsultationId())
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));

        // Vérifier que l'utilisateur est participant
        verifierEstParticipant(consultation, expediteur);

        // Créer le message
        Message message = Message.builder()
                .consultation(consultation)
                .expediteur(expediteur)
                .typeMessage(request.getTypeMessage() != null ? request.getTypeMessage() : TypeMessage.TEXTE)
                .contenu(request.getContenu())
                .build();

        message = messageRepository.save(message);

        // Envoyer via WebSocket
        MessageResponse response = mapToResponse(message, expediteur);
        messagingTemplate.convertAndSend(
                "/topic/consultation/" + consultation.getSalleChatId(),
                response
        );


        log.info("Message envoyé avec succès. ID: {}", message.getId());
        return response;
    }

    /**
     * Récupérer les messages d'une consultation
     */
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(Long consultationId) {
        Utilisateur utilisateur = getUtilisateurConnecte();
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));

        verifierEstParticipant(consultation, utilisateur);

        List<Message> messages = messageRepository.findByConsultationIdAndSupprimeOrderByDateEnvoiAsc(
                consultationId, false
        );

        return messages.stream()
                .map(msg -> mapToResponse(msg, utilisateur))
                .collect(Collectors.toList());
    }

    /**
     * Marquer un message comme lu
     */
    public void marquerCommeLu(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message non trouvé"));

        Utilisateur utilisateur = getUtilisateurConnecte();

        // Vérifier que l'utilisateur n'est pas l'expéditeur
        if (!message.getExpediteur().getId().equals(utilisateur.getId())) {
            message.marquerCommeLu();
            messageRepository.save(message);
        }
    }

    /**
     * Marquer tous les messages d'une consultation comme lus
     */
    public void marquerTousCommeLus(Long consultationId) {
        Utilisateur utilisateur = getUtilisateurConnecte();
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation non trouvée"));

        verifierEstParticipant(consultation, utilisateur);

        messageRepository.marquerTousCommeLus(consultationId, utilisateur.getId(), Instant.now());
    }

    /**
     * Récupérer le nombre de messages non lus
     */
    @Transactional(readOnly = true)
    public Long getNombreMessagesNonLus(Long consultationId) {
        Utilisateur utilisateur = getUtilisateurConnecte();
        return messageRepository.countMessagesNonLusByConsultation(consultationId, utilisateur.getId());
    }

    /**
     * Supprimer un message
     */
    public void supprimerMessage(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message non trouvé"));

        Utilisateur utilisateur = getUtilisateurConnecte();

        // Vérifier que l'utilisateur est l'expéditeur
        if (!message.getExpediteur().getId().equals(utilisateur.getId())) {
            throw new ForbiddenException("Vous ne pouvez supprimer que vos propres messages");
        }

        message.supprimer();
        messageRepository.save(message);
    }

    // ========== Méthodes utilitaires ==========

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

    private MessageResponse mapToResponse(Message message, Utilisateur utilisateurConnecte) {
        return MessageResponse.builder()
                .id(message.getId())
                .consultationId(message.getConsultation().getId())
                .expediteur(mapUtilisateurToSimple(message.getExpediteur()))
                .typeMessage(message.getTypeMessage())
                .contenu(message.getContenu())
                .fichierUrl(message.getFichierUrl())
                .fichierNom(message.getFichierNom())
                .fichierType(message.getFichierType())
                .fichierTaille(message.getFichierTaille())
                .dateEnvoi(message.getDateEnvoi())
                .dateLecture(message.getDateLecture())
                .lu(message.getLu())
                .estDuCitoyen(message.getExpediteur().getId().equals(
                        message.getConsultation().getCitoyen().getId()))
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
}

