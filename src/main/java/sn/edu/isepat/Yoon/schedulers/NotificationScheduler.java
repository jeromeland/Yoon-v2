package sn.edu.isepat.Yoon.schedulers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import sn.edu.isepat.Yoon.services.notifications.NotificationService;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private final NotificationService notificationService;

    // Envoyer des rappels quotidiens
    @Scheduled(cron = "0 0 9 * * ?") // Tous les jours à 9h
    public void envoyerRappelsQuotidiens() {
        log.info("Envoi des rappels quotidiens");
        // Logique pour envoyer des rappels
    }

    // Nettoyer les anciennes notifications
    @Scheduled(cron = "0 0 2 * * ?") // Tous les jours à 2h du matin
    public void nettoyerAnciennesNotifications() {
        log.info("Nettoyage des anciennes notifications");
        // Archiver les notifications de plus de 30 jours
    }
}