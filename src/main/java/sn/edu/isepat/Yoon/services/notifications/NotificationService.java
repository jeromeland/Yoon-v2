package sn.edu.isepat.Yoon.services.notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import sn.edu.isepat.Yoon.enums.TypeNotification;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {



//     private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final InAppNotificationService inAppNotificationService;

    @Value("${app.mail.from:noreply@yoon.sn}")
    private String fromEmail;

    @Value("${app.mail.enabled:false}")
    private boolean emailEnabled;

    @Value("${app.name:Yoon}")
    private String appName;

    @Value("${app.url:http://localhost:3000}")
    private String appUrl;

    /**
     * Envoyer une notification de bienvenue à un nouvel expert
     */
    @Async
    public void sendWelcomeExpertNotification( Long userId ,String email, String nomComplet) {
        log.info("Envoi de notification de bienvenue à : {}", email);

        // Créer une notification in-app
        inAppNotificationService.createSystemNotification(
                userId,
                "Bienvenue sur " + appName,
                String.format("Bonjour %s, votre inscription en tant qu'expert juridique a été enregistrée avec succès. " +
                        "Votre numéro de barreau est en cours de vérification.", nomComplet),
                TypeNotification.EXPERT_BIENVENUE,
                "/profil/expert"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = String.format("Bienvenue sur %s - Votre inscription en tant qu'expert juridique", appName);

            String textContent = String.format(
                    "Bonjour %s,\n\n" +
                            "Bienvenue sur %s !\n\n" +
                            "Votre inscription en tant qu'expert juridique a été enregistrée avec succès.\n" +
                            "Votre numéro de barreau est en cours de vérification. Vous serez notifié dès que la vérification sera terminée.\n\n" +
                            "En attendant, vous pouvez compléter votre profil en vous connectant à votre espace personnel.\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    nomComplet, appName, appName
            );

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

        // Créer une notification in-app
        inAppNotificationService.createSystemNotification(
                userId,
                "Votre numéro de barreau a été vérifié",
                "Bonne nouvelle ! Votre numéro de barreau a été vérifié avec succès. " +
                        "Votre profil d'expert juridique est maintenant actif.",
                TypeNotification.EXPERT_BARREAU_VALIDE,
                "/profil/expert"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Votre numéro de barreau a été vérifié avec succès";

            String textContent = String.format(
                    "Bonjour,\n\n" +
                            "Bonne nouvelle ! Votre numéro de barreau a été vérifié avec succès.\n" +
                            "Votre profil d'expert juridique est maintenant actif sur %s.\n\n" +
                            "Vous pouvez désormais :\n" +
                            "- Recevoir des demandes de consultation\n" +
                            "- Répondre aux questions juridiques\n" +
                            "- Proposer vos services aux utilisateurs\n\n" +
                            "Connectez-vous à votre espace pour commencer : %s\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    appName, appUrl, appName
            );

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

        // Créer une notification in-app
        inAppNotificationService.createSystemNotification(
                userId,
                "Problème avec la vérification de votre numéro de barreau",
                String.format("Nous n'avons pas pu vérifier votre numéro de barreau. Raison : %s. " +
                        "Veuillez vérifier vos informations et réessayer.", reason),
                TypeNotification.EXPERT_BARREAU_REJETE,
                "/profil/expert/edit"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Problème avec la vérification de votre numéro de barreau";

            String textContent = String.format(
                    "Bonjour,\n\n" +
                            "Nous n'avons pas pu vérifier votre numéro de barreau.\n\n" +
                            "Raison : %s\n\n" +
                            "Que faire maintenant ?\n" +
                            "1. Vérifiez que votre numéro de barreau est correct\n" +
                            "2. Assurez-vous qu'il est actif et en règle\n" +
                            "3. Contactez notre support si le problème persiste\n\n" +
                            "Vous pouvez mettre à jour votre numéro de barreau depuis votre profil : %s\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    reason, appUrl, appName
            );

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

        // Créer une notification in-app
        inAppNotificationService.createSystemNotification(
                userId,
                "Félicitations ! Vous êtes maintenant un expert certifié",
                "Excellente nouvelle ! Vous avez obtenu la certification d'expert. " +
                        "Cette certification vous apporte une meilleure visibilité et la confiance des utilisateurs.",
                TypeNotification.EXPERT_CERTIFIE,
                "/profil/expert"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Félicitations ! Vous êtes maintenant un expert certifié";

            String textContent = String.format(
                    "Bonjour,\n\n" +
                            "Excellente nouvelle ! Vous avez obtenu la certification d'expert sur %s.\n\n" +
                            "Cette certification vous apporte :\n" +
                            "- Un badge \"Expert Certifié\" sur votre profil\n" +
                            "- Une meilleure visibilité dans les résultats de recherche\n" +
                            "- La confiance accrue des utilisateurs\n" +
                            "- L'accès à des fonctionnalités premium\n\n" +
                            "Continuez votre excellent travail !\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    appName, appName
            );

            sendSimpleEmail(email, subject, textContent);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de certification", e);
        }
    }

    /**
     * Notification de nouvelle consultation
     */
    @Async
    public void sendNewConsultationNotification(Long expertId, String expertEmail, String clientName, String consultationType) {
        log.info("Envoi de notification de nouvelle consultation à : {}", expertEmail);

        // Créer une notification in-app
        inAppNotificationService.createSystemNotification(
                expertId,
                "Nouvelle demande de consultation",
                String.format("Vous avez reçu une nouvelle demande de consultation de %s pour : %s",
                        clientName, consultationType),
                TypeNotification.CONSULTATION_NOUVELLE,
                "/consultations"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", expertEmail);
            return;
        }

        try {
            String subject = "Nouvelle demande de consultation";

            String textContent = String.format(
                    "Bonjour,\n\n" +
                            "Vous avez reçu une nouvelle demande de consultation.\n\n" +
                            "Client : %s\n" +
                            "Type : %s\n\n" +
                            "Connectez-vous pour voir les détails et répondre : %s\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    clientName, consultationType, appUrl, appName
            );

            sendSimpleEmail(expertEmail, subject, textContent);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de nouvelle consultation", e);
        }
    }

    /**
     * Notification de nouvelle évaluation
     */
    @Async
    public void sendNewEvaluationNotification(Long expertId, String expertEmail, int rating, String comment) {
        log.info("Envoi de notification de nouvelle évaluation à : {}", expertEmail);

        String stars = "⭐".repeat(rating);

        // Créer une notification in-app
        inAppNotificationService.createSystemNotification(
                expertId,
                "Nouvelle évaluation reçue",
                String.format("Un client a évalué vos services : %s (%d/5). %s",
                        stars, rating, comment != null && !comment.isEmpty() ? "Commentaire : " + comment : ""),
                TypeNotification.EVALUATION_NOUVELLE,
                "/evaluations"
        );

        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", expertEmail);
            return;
        }

        try {
            String subject = "Vous avez reçu une nouvelle évaluation";

            String textContent = String.format(
                    "Bonjour,\n\n" +
                            "Un client a évalué vos services.\n\n" +
                            "Note : %s (%d/5)\n" +
                            "Commentaire : %s\n\n" +
                            "Consultez toutes vos évaluations : %s\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    stars, rating, comment != null ? comment : "Aucun commentaire", appUrl, appName
            );

            sendSimpleEmail(expertEmail, subject, textContent);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de nouvelle évaluation", e);
        }
    }

    /**
     * Rappel de compléter le profil
     */
    @Async
    public void sendProfileCompletionReminder(Long userId, String email, String nomComplet) {
        log.info("Envoi de rappel de complétion de profil à : {}", email);

        // Créer une notification in-app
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

            String textContent = String.format(
                    "Bonjour %s,\n\n" +
                            "Nous avons remarqué que votre profil d'expert juridique n'est pas encore complet.\n\n" +
                            "Un profil complet vous permet de :\n" +
                            "- Attirer plus de clients\n" +
                            "- Inspirer confiance\n" +
                            "- Augmenter vos chances d'être certifié\n\n" +
                            "Éléments manquants :\n" +
                            "- Photo de profil\n" +
                            "- Biographie détaillée\n" +
                            "- Spécialités\n" +
                            "- Tarifs de consultation\n\n" +
                            "Complétez votre profil maintenant : %s\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    nomComplet, appUrl, appName
            );

            sendSimpleEmail(email, subject, textContent);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi du rappel de complétion de profil", e);
        }
    }

    // ===== Méthodes utilitaires =====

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

            // mailSender.send(message);
            log.info("Email envoyé avec succès à : {}", to);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email simple à : {}", to, e);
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

    /**
     * Envoyer une notification push (à implémenter avec Firebase ou autre)
     */
//    @Async
//    public void sendPushNotification(String userId, String title, String body) {
//        log.info("Envoi de notification push à l'utilisateur {} : {}", userId, title);
//        // TODO: Implémenter l'envoi de notifications push avec Firebase Cloud Messaging
//    }




    /**
     * Notification de mise à jour d'un texte juridique
     */
    @Async
    public void notifierMiseAJourTexteJuridique(Long texteId, String titre, String description) {
        log.info("Notification de mise à jour du texte juridique : {}", titre);

        // Récupérer tous les utilisateurs abonnés à ce texte ou intéressés par ce type de texte
        // Pour l'instant, on peut créer une notification système générale

        String message = String.format(
                "Le texte juridique \"%s\" a été mis à jour. %s",
                titre,
                description != null && !description.isEmpty() ? description : ""
        );

        // Créer une notification pour les administrateurs ou utilisateurs concernés
        // Note: Vous devrez adapter cette méthode selon votre logique métier
        // pour déterminer quels utilisateurs doivent être notifiés

        log.info("Notification de mise à jour créée pour le texte {} : {}", texteId, titre);

        // TODO: Implémenter la logique pour récupérer et notifier les utilisateurs concernés
        // Par exemple:
        // List<Long> subscribedUserIds = texteJuridiqueService.getSubscribedUsers(texteId);
        // for (Long userId : subscribedUserIds) {
        //     inAppNotificationService.createSystemNotification(
        //         userId,
        //         "Mise à jour d'un texte juridique",
        //         message,
        //         TypeNotification.TEXTE_JURIDIQUE_MAJ,
        //         "/textes-juridiques/" + texteId
        //     );
        // }
    }

    /**
     * Notification de nouveau message dans une discussion
     */
    @Async
    public void notifierMessageDiscussion(Long expediteurId, Long destinataireId, String message) {
        log.info("Notification de nouveau message de {} vers {}", expediteurId, destinataireId);

        // Créer une notification in-app pour le destinataire
        String shortMessage = message.length() > 100
                ? message.substring(0, 97) + "..."
                : message;

        inAppNotificationService.createSystemNotification(
                destinataireId,
                "Nouveau message",
                "Vous avez reçu un nouveau message : " + shortMessage,
                TypeNotification.MESSAGE_NOUVEAU,
                "/messages/" + expediteurId
        );

        // Optionnel: Envoyer une notification par email si l'utilisateur a activé cette option
        // if (shouldSendEmailNotification(destinataireId)) {
        //     User destinataire = userService.findById(destinataireId);
        //     sendNewMessageEmail(destinataire.getEmail(), shortMessage);
        // }
    }

    /**
     * Envoyer un email pour un nouveau message (méthode optionnelle)
     */
    private void sendNewMessageEmail(String email, String messagePreview) {
        if (!emailEnabled) {
            log.info("Emails désactivés - Notification simulée pour : {}", email);
            return;
        }

        try {
            String subject = "Vous avez reçu un nouveau message";

            String textContent = String.format(
                    "Bonjour,\n\n" +
                            "Vous avez reçu un nouveau message sur %s.\n\n" +
                            "Aperçu : %s\n\n" +
                            "Connectez-vous pour lire et répondre : %s\n\n" +
                            "Cordialement,\n" +
                            "L'équipe %s",
                    appName, messagePreview, appUrl + "/messages", appName
            );

            sendSimpleEmail(email, subject, textContent);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de nouveau message", e);
        }
    }
}
