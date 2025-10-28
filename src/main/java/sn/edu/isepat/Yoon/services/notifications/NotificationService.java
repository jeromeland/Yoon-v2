package sn.edu.isepat.Yoon.services.notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import sn.edu.isepat.Yoon.entities.Consultation;
import sn.edu.isepat.Yoon.entities.DocumentConsultation;
import sn.edu.isepat.Yoon.entities.Evaluation;
import sn.edu.isepat.Yoon.entities.ExpertJuridique;
import sn.edu.isepat.Yoon.enums.TypeNotification;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final InAppNotificationService inAppNotificationService;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${app.mail.from:noreply@yoon.sn}")
    private String fromEmail;

    @Value("${app.mail.enabled:false}")
    private boolean emailEnabled;

    @Value("${app.name:Yoon}")
    private String appName;

    @Value("${app.url:http://localhost:3000}")
    private String appUrl;

    // ===== NOTIFICATIONS EXPERTS =====

    /**
     * Envoyer une notification de bienvenue à un nouvel expert
     */
    @Async
    public void sendWelcomeExpertNotification(Long userId, String email, String nomComplet) {
        log.info("Envoi de notification de bienvenue à : {}", email);

        inAppNotificationService.createSystemNotification(
                userId,
                "Bienvenue sur " + appName,
                """
                Bonjour %s, votre inscription en tant qu'expert juridique a été enregistrée avec succès. \
                Votre numéro de barreau est en cours de vérification.\
                """.formatted(nomComplet),
                TypeNotification.EXPERT_BIENVENUE,
                "/profil/expert"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Bienvenue sur %s - Votre inscription en tant qu'expert juridique".formatted(appName);
            String textContent = """
                    Bonjour %s,
                    
                    Bienvenue sur %s !
                    
                    Votre inscription en tant qu'expert juridique a été enregistrée avec succès.
                    Votre numéro de barreau est en cours de vérification. Vous serez notifié dès que la vérification sera terminée.
                    
                    En attendant, vous pouvez compléter votre profil en vous connectant à votre espace personnel.
                    
                    Cordialement,
                    L'équipe %s
                    """.formatted(nomComplet, appName, appName);

            sendSimpleEmail(email, subject, textContent);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de bienvenue", e);
        }
    }

    /**
     * Notification de succès de validation du barreau
     */
    @Async
    public void sendBarreauValidationSuccess(Long userId, String email) {
        log.info("Envoi de notification de validation du barreau à : {}", email);

        inAppNotificationService.createSystemNotification(
                userId,
                "Votre numéro de barreau a été vérifié",
                "Bonne nouvelle ! Votre numéro de barreau a été vérifié avec succès. Votre profil d'expert juridique est maintenant actif.",
                TypeNotification.EXPERT_BARREAU_VALIDE,
                "/profil/expert"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Votre numéro de barreau a été vérifié avec succès";
            String textContent = """
                    Bonjour,
                    
                    Bonne nouvelle ! Votre numéro de barreau a été vérifié avec succès.
                    Votre profil d'expert juridique est maintenant actif sur %s.
                    
                    Vous pouvez désormais :
                    - Recevoir des demandes de consultation
                    - Répondre aux questions juridiques
                    - Proposer vos services aux utilisateurs
                    
                    Connectez-vous à votre espace pour commencer : %s
                    
                    Cordialement,
                    L'équipe %s
                    """.formatted(appName, appUrl, appName);

            sendSimpleEmail(email, subject, textContent);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de validation du barreau", e);
        }
    }

    /**
     * Notification d'échec de validation du barreau
     */
    @Async
    public void sendBarreauValidationFailure(Long userId, String email, String reason) {
        log.info("Envoi de notification d'échec de validation du barreau à : {}", email);

        inAppNotificationService.createSystemNotification(
                userId,
                "Problème avec la vérification de votre numéro de barreau",
                "Nous n'avons pas pu vérifier votre numéro de barreau. Raison : %s. Veuillez vérifier vos informations et réessayer.".formatted(reason),
                TypeNotification.EXPERT_BARREAU_REJETE,
                "/profil/expert/edit"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Problème avec la vérification de votre numéro de barreau";
            String textContent = """
                    Bonjour,
                    
                    Nous n'avons pas pu vérifier votre numéro de barreau.
                    
                    Raison : %s
                    
                    Que faire maintenant ?
                    1. Vérifiez que votre numéro de barreau est correct
                    2. Assurez-vous qu'il est actif et en règle
                    3. Contactez notre support si le problème persiste
                    
                    Vous pouvez mettre à jour votre numéro de barreau depuis votre profil : %s
                    
                    Cordialement,
                    L'équipe %s
                    """.formatted(reason, appUrl, appName);

            sendSimpleEmail(email, subject, textContent);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email d'échec de validation", e);
        }
    }

    /**
     * Notification de certification
     */
    @Async
    public void sendCertificationNotification(Long userId, String email) {
        log.info("Envoi de notification de certification à : {}", email);

        inAppNotificationService.createSystemNotification(
                userId,
                "Félicitations ! Vous êtes maintenant un expert certifié",
                "Excellente nouvelle ! Vous avez obtenu la certification d'expert. Cette certification vous apporte une meilleure visibilité et la confiance des utilisateurs.",
                TypeNotification.EXPERT_CERTIFIE,
                "/profil/expert"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Félicitations ! Vous êtes maintenant un expert certifié";
            String textContent = """
                    Bonjour,
                    
                    Excellente nouvelle ! Vous avez obtenu la certification d'expert sur %s.
                    
                    Cette certification vous apporte :
                    - Un badge "Expert Certifié" sur votre profil
                    - Une meilleure visibilité dans les résultats de recherche
                    - La confiance accrue des utilisateurs
                    - L'accès à des fonctionnalités premium
                    
                    Continuez votre excellent travail !
                    
                    Cordialement,
                    L'équipe %s
                    """.formatted(appName, appName);

            sendSimpleEmail(email, subject, textContent);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de certification", e);
        }
    }

    /**
     * Rappel de compléter le profil
     */
    @Async
    public void sendProfileCompletionReminder(Long userId, String email, String nomComplet) {
        log.info("Envoi de rappel de complétion de profil à : {}", email);

        inAppNotificationService.createSystemNotification(
                userId,
                "Complétez votre profil d'expert",
                "Votre profil n'est pas encore complet. Un profil complet vous permet d'attirer plus de clients et d'inspirer confiance.",
                TypeNotification.EXPERT_PROFIL_INCOMPLET,
                "/profil/expert/edit"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Complétez votre profil d'expert juridique";
            String textContent = """
                    Bonjour %s,
                    
                    Nous avons remarqué que votre profil d'expert juridique n'est pas encore complet.
                    
                    Un profil complet vous permet de :
                    - Attirer plus de clients
                    - Inspirer confiance
                    - Augmenter vos chances d'être certifié
                    
                    Éléments manquants :
                    - Photo de profil
                    - Biographie détaillée
                    - Spécialités
                    - Tarifs de consultation
                    
                    Complétez votre profil maintenant : %s
                    
                    Cordialement,
                    L'équipe %s
                    """.formatted(nomComplet, appUrl, appName);

            sendSimpleEmail(email, subject, textContent);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi du rappel de complétion de profil", e);
        }
    }

    // ===== NOTIFICATIONS CONSULTATIONS =====

    /**
     * Notifier l'expert d'une nouvelle demande de consultation
     */
    @Async
    public void envoyerNotificationNouvelleConsultation(ExpertJuridique expert, Consultation consultation) {
        log.info("Envoi de notification nouvelle consultation à l'expert ID: {}", expert.getId());

        String clientName = consultation.getCitoyen().getNomComplet();
        String consultationType = consultation.getTypeConsultation().getDescription();

        // Notification in-app
        inAppNotificationService.createSystemNotification(
                expert.getUtilisateur().getId(),
                "Nouvelle demande de consultation",
                "Vous avez reçu une nouvelle demande de consultation de %s pour : %s".formatted(clientName, consultationType),
                TypeNotification.CONSULTATION_NOUVELLE,
                "/consultations"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", expert.getUtilisateur().getEmail());
            return;
        }

        try {
            String subject = "Nouvelle demande de consultation - " + appName;
            String textContent = """
                    Bonjour %s,
                    
                    Vous avez reçu une nouvelle demande de consultation :
                    
                    Sujet : %s
                    De : %s
                    Type : %s
                    
                    Connectez-vous pour consulter les détails et répondre : %s
                    
                    Cordialement,
                    L'équipe %s
                    """.formatted(
                    expert.getUtilisateur().getPrenom(),
                    consultation.getSujet(),
                    clientName,
                    consultationType,
                    appUrl,
                    appName
            );

            sendSimpleEmail(expert.getUtilisateur().getEmail(), subject, textContent);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de notification", e);
        }

        envoyerNotificationWebSocket(expert.getUtilisateur().getId(), "nouvelle_consultation", "Nouvelle demande de consultation");
    }

    /**
     * Notifier le citoyen que sa consultation a été acceptée
     */
    @Async
    public void envoyerNotificationConsultationAcceptee(Consultation consultation) {
        log.info("Envoi de notification consultation acceptée au citoyen ID: {}", consultation.getCitoyen().getId());

        if (emailEnabled) {
            try {
                String subject = "Consultation acceptée - " + appName;
                String textContent = """
                        Bonjour %s,
                        
                        Votre demande de consultation a été acceptée par %s.
                        
                        Sujet : %s
                        Date : %s
                        Montant : %s %s
                        
                        Veuillez procéder au paiement pour confirmer votre rendez-vous.
                        
                        Cordialement,
                        L'équipe %s
                        """.formatted(
                        consultation.getCitoyen().getPrenom(),
                        consultation.getExpert().getNomCompletExpert(),
                        consultation.getSujet(),
                        consultation.getDateRendezVous(),
                        consultation.getMontant(),
                        consultation.getDevise(),
                        appName
                );

                sendSimpleEmail(consultation.getCitoyen().getEmail(), subject, textContent);
            } catch (Exception e) {
                log.error("Erreur lors de l'envoi de l'email", e);
            }
        }

        envoyerNotificationWebSocket(consultation.getCitoyen().getId(), "consultation_acceptee", "Votre consultation a été acceptée");
    }

    /**
     * Notifier le citoyen que sa consultation a été refusée
     */
    @Async
    public void envoyerNotificationConsultationRefusee(Consultation consultation) {
        log.info("Envoi de notification consultation refusée au citoyen ID: {}", consultation.getCitoyen().getId());

        if (emailEnabled) {
            try {
                String motif = consultation.getMotifAnnulation() != null ? consultation.getMotifAnnulation() : "Non spécifié";
                String subject = "Consultation refusée - " + appName;
                String textContent = """
                        Bonjour %s,
                        
                        Votre demande de consultation a été refusée par %s.
                        
                        Sujet : %s
                        Motif : %s
                        
                        Vous pouvez rechercher un autre expert disponible.
                        
                        Cordialement,
                        L'équipe %s
                        """.formatted(
                        consultation.getCitoyen().getPrenom(),
                        consultation.getExpert().getNomCompletExpert(),
                        consultation.getSujet(),
                        motif,
                        appName
                );

                sendSimpleEmail(consultation.getCitoyen().getEmail(), subject, textContent);
            } catch (Exception e) {
                log.error("Erreur lors de l'envoi de l'email", e);
            }
        }

        envoyerNotificationWebSocket(consultation.getCitoyen().getId(), "consultation_refusee", "Votre consultation a été refusée");
    }

    /**
     * Notifier que le paiement est confirmé
     */
    @Async
    public void envoyerNotificationPaiementConfirme(Consultation consultation) {
        log.info("Envoi de notification paiement confirmé pour la consultation ID: {}", consultation.getId());

        if (emailEnabled) {
            // Notifier le citoyen
            try {
                String subject = "Paiement confirmé - " + appName;
                String textContent = """
                        Bonjour %s,
                        
                        Votre paiement a été confirmé avec succès.
                        
                        Consultation : %s
                        Expert : %s
                        Date : %s
                        Montant : %s %s
                        
                        Votre rendez-vous est confirmé !
                        
                        Cordialement,
                        L'équipe %s
                        """.formatted(
                        consultation.getCitoyen().getPrenom(),
                        consultation.getSujet(),
                        consultation.getExpert().getNomCompletExpert(),
                        consultation.getDateRendezVous(),
                        consultation.getMontant(),
                        consultation.getDevise(),
                        appName
                );

                sendSimpleEmail(consultation.getCitoyen().getEmail(), subject, textContent);
            } catch (Exception e) {
                log.error("Erreur lors de l'envoi de l'email au citoyen", e);
            }

            // Notifier l'expert
            try {
                String subject = "Paiement reçu - " + appName;
                String textContent = """
                        Bonjour %s,
                        
                        Le paiement pour la consultation a été reçu.
                        
                        Consultation : %s
                        Client : %s
                        Date : %s
                        
                        Cordialement,
                        L'équipe %s
                        """.formatted(
                        consultation.getExpert().getUtilisateur().getPrenom(),
                        consultation.getSujet(),
                        consultation.getCitoyen().getNomComplet(),
                        consultation.getDateRendezVous(),
                        appName
                );

                sendSimpleEmail(consultation.getExpert().getUtilisateur().getEmail(), subject, textContent);
            } catch (Exception e) {
                log.error("Erreur lors de l'envoi de l'email à l'expert", e);
            }
        }

        envoyerNotificationWebSocket(consultation.getCitoyen().getId(), "paiement_confirme", "Paiement confirmé");
        envoyerNotificationWebSocket(consultation.getExpert().getUtilisateur().getId(), "paiement_recu", "Paiement reçu");
    }

    /**
     * Notifier que le paiement a échoué
     */
    @Async
    public void envoyerNotificationPaiementEchoue(Consultation consultation, String motif) {
        log.info("Envoi de notification paiement échoué pour la consultation ID: {}", consultation.getId());

        if (emailEnabled) {
            try {
                String subject = "Échec du paiement - " + appName;
                String textContent = """
                        Bonjour %s,
                        
                        Le paiement pour votre consultation a échoué.
                        
                        Motif : %s
                        
                        Veuillez réessayer ou contacter notre support.
                        
                        Cordialement,
                        L'équipe %s
                        """.formatted(consultation.getCitoyen().getPrenom(), motif, appName);

                sendSimpleEmail(consultation.getCitoyen().getEmail(), subject, textContent);
            } catch (Exception e) {
                log.error("Erreur lors de l'envoi de l'email", e);
            }
        }

        envoyerNotificationWebSocket(consultation.getCitoyen().getId(), "paiement_echoue", "Échec du paiement");
    }

    /**
     * Notifier que la consultation a démarré
     */
    @Async
    public void envoyerNotificationConsultationDemarree(Consultation consultation) {
        envoyerNotificationWebSocket(consultation.getCitoyen().getId(), "consultation_demarree", "La consultation a commencé");
        envoyerNotificationWebSocket(consultation.getExpert().getUtilisateur().getId(), "consultation_demarree", "La consultation a commencé");
    }

    /**
     * Notifier que la consultation est terminée
     */
    @Async
    public void envoyerNotificationConsultationTerminee(Consultation consultation) {
        log.info("Envoi de notification consultation terminée pour la consultation ID: {}", consultation.getId());

        if (emailEnabled) {
            try {
                String subject = "Consultation terminée - " + appName;
                String textContent = """
                        Bonjour %s,
                        
                        Votre consultation avec %s est terminée.
                        
                        N'oubliez pas d'évaluer votre expérience !
                        
                        Cordialement,
                        L'équipe %s
                        """.formatted(
                        consultation.getCitoyen().getPrenom(),
                        consultation.getExpert().getNomCompletExpert(),
                        appName
                );

                sendSimpleEmail(consultation.getCitoyen().getEmail(), subject, textContent);
            } catch (Exception e) {
                log.error("Erreur lors de l'envoi de l'email", e);
            }
        }

        envoyerNotificationWebSocket(consultation.getCitoyen().getId(), "consultation_terminee", "Consultation terminée - N'oubliez pas d'évaluer");
    }

    /**
     * Notifier d'une annulation par le citoyen
     */
    @Async
    public void envoyerNotificationAnnulationParCitoyen(Consultation consultation) {
        envoyerNotificationWebSocket(consultation.getExpert().getUtilisateur().getId(), "consultation_annulee", "Consultation annulée par le citoyen");
    }

    /**
     * Notifier d'une annulation par l'expert
     */
    @Async
    public void envoyerNotificationAnnulationParExpert(Consultation consultation) {
        envoyerNotificationWebSocket(consultation.getCitoyen().getId(), "consultation_annulee", "Consultation annulée par l'expert");
    }

    // ===== NOTIFICATIONS ÉVALUATIONS =====

    /**
     * Notification de nouvelle évaluation
     */
    @Async
    public void sendNewEvaluationNotification(Long expertId, String expertEmail, int rating, String comment) {
        log.info("Envoi de notification de nouvelle évaluation à : {}", expertEmail);

        String stars = "⭐".repeat(rating);
        String commentText = (comment != null && !comment.isEmpty()) ? "Commentaire : " + comment : "";

        inAppNotificationService.createSystemNotification(
                expertId,
                "Nouvelle évaluation reçue",
                "Un client a évalué vos services : %s (%d/5). %s".formatted(stars, rating, commentText),
                TypeNotification.EVALUATION_NOUVELLE,
                "/evaluations"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", expertEmail);
            return;
        }

        try {
            String subject = "Vous avez reçu une nouvelle évaluation";
            String textContent = """
                    Bonjour,
                    
                    Un client a évalué vos services.
                    
                    Note : %s (%d/5)
                    Commentaire : %s
                    
                    Consultez toutes vos évaluations : %s
                    
                    Cordialement,
                    L'équipe %s
                    """.formatted(stars, rating, comment != null ? comment : "Aucun commentaire", appUrl, appName);

            sendSimpleEmail(expertEmail, subject, textContent);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de nouvelle évaluation", e);
        }
    }

    // ===== NOTIFICATIONS MESSAGES ET DOCUMENTS =====

    /**
     * Notification de nouveau message dans une discussion
     */
    @Async
    public void notifierMessageDiscussion(Long expediteurId, Long destinataireId, String message) {
        log.info("Notification de nouveau message de {} vers {}", expediteurId, destinataireId);

        String shortMessage = message.length() > 100 ? message.substring(0, 97) + "..." : message;

        inAppNotificationService.createSystemNotification(
                destinataireId,
                "Nouveau message",
                "Vous avez reçu un nouveau message : " + shortMessage,
                TypeNotification.MESSAGE_NOUVEAU,
                "/messages/" + expediteurId
        );
    }

    // ===== NOTIFICATIONS SYSTÈME =====

    /**
     * Notification de mise à jour d'un texte juridique
     */
    @Async
    public void notifierMiseAJourTexteJuridique(Long texteId, String titre, String description) {
        log.info("Notification de mise à jour du texte juridique : {}", titre);

        String message = "Le texte juridique \"%s\" a été mis à jour. %s".formatted(
                titre,
                description != null && !description.isEmpty() ? description : ""
        );

        log.info("Notification de mise à jour créée pour le texte {} : {}", texteId, titre);

        // TODO: Implémenter la logique pour récupérer et notifier les utilisateurs concernés
    }

    // ===== MÉTHODES UTILITAIRES =====

    /**
     * Envoyer un email simple (texte uniquement)
     */
    private void sendSimpleEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            log.info("Email envoyé avec succès à : {}", to);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email simple à : {}", to, e);
        }
    }

    /**
     * Envoyer une notification en temps réel via WebSocket
     */
    private void envoyerNotificationWebSocket(Long userId, String type, String message) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", type);
            notification.put("message", message);
            notification.put("timestamp", System.currentTimeMillis());

            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/notifications",
                    notification
            );
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de la notification WebSocket", e);
        }
    }

    /**
     * Envoyer une notification SMS (à implémenter avec Twilio ou autre)
     */
    @Async
    public void sendSmsNotification(String phoneNumber, String message) {
        log.info("Envoi de SMS à {} : {}", phoneNumber, message);
        // TODO: Implémenter l'envoi de SMS avec Twilio, Orange API, ou autre service
    }

    public void envoyerNotificationNouveauDocument(Consultation consultation, DocumentConsultation document) {
    }

    public void envoyerNotificationNouvelleEvaluation(ExpertJuridique expert, Evaluation evaluation) {
    }
}