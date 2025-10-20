package sn.edu.isepat.Yoon.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.dtos.notification.NotificationDTO;
import sn.edu.isepat.Yoon.dtos.notification.NotificationStatsDTO;
import sn.edu.isepat.Yoon.dtos.notification.CreateNotificationRequest;
import sn.edu.isepat.Yoon.services.notifications.InAppNotificationService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final InAppNotificationService inAppNotificationService;

    /**
     * Récupérer toutes les notifications d'un utilisateur (paginées)
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("@securityService.isCurrentUser(#userId) or hasRole('ADMIN')")
    public ResponseEntity<Page<NotificationDTO>> getUserNotifications(
            @PathVariable Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(inAppNotificationService.getNotificationsUtilisateur(userId, pageable));
    }

    /**
     * Récupérer uniquement les notifications non lues
     */
    @GetMapping("/user/{userId}/unread")
    @PreAuthorize("@securityService.isCurrentUser(#userId) or hasRole('ADMIN')")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(inAppNotificationService.getNotificationsNonLues(userId));
    }

    /**
     * Obtenir les statistiques de notifications
     */
    @GetMapping("/user/{userId}/stats")
    @PreAuthorize("@securityService.isCurrentUser(#userId) or hasRole('ADMIN')")
    public ResponseEntity<NotificationStatsDTO> getStats(@PathVariable Long userId) {
        return ResponseEntity.ok(inAppNotificationService.getStats(userId));
    }

    /**
     * Marquer une notification comme lue
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long notificationId) {
        inAppNotificationService.marquerCommeLu(notificationId);
        return ResponseEntity.ok().build();
    }

    /**
     * Marquer toutes les notifications comme lues
     */
    @PutMapping("/user/{userId}/read-all")
    @PreAuthorize("@securityService.isCurrentUser(#userId) or hasRole('ADMIN')")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long userId) {
        inAppNotificationService.marquerToutCommeLu(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Archiver une notification
     */
    @PutMapping("/{notificationId}/archive")
    public ResponseEntity<Void> archiveNotification(@PathVariable Long notificationId) {
        inAppNotificationService.archiver(notificationId);
        return ResponseEntity.ok().build();
    }

    /**
     * Créer une nouvelle notification (admin uniquement)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationDTO> createNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        return ResponseEntity.ok(inAppNotificationService.createNotification(request));
    }
}
