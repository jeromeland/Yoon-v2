package sn.edu.isepat.Yoon.services.notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.notification.NotificationDTO;
import sn.edu.isepat.Yoon.dtos.notification.NotificationStatsDTO;
import sn.edu.isepat.Yoon.dtos.notification.CreateNotificationRequest;
import sn.edu.isepat.Yoon.entities.Notification;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.enums.TypeNotification;
import sn.edu.isepat.Yoon.exceptions.users.ResourceNotFoundException;
import sn.edu.isepat.Yoon.repositories.NotificationRepository;
import sn.edu.isepat.Yoon.repositories.UtilisateurRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InAppNotificationService {

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Récupérer toutes les notifications d'un utilisateur (paginées)
     */
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getNotificationsUtilisateur(Long userId, Pageable pageable) {
        log.debug("Récupération des notifications pour l'utilisateur {}", userId);
        return notificationRepository.findByUtilisateurIdOrderByDateCreationDesc(userId, pageable)
                .map(this::toDTO);
    }

    /**
     * Récupérer uniquement les notifications non lues
     */
    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotificationsNonLues(Long userId) {
        log.debug("Récupération des notifications non lues pour l'utilisateur {}", userId);
        return notificationRepository.findByUtilisateurIdAndLueFalseOrderByDateCreationDesc(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtenir les statistiques de notifications d'un utilisateur
     */
    @Transactional(readOnly = true)
    public NotificationStatsDTO getStats(Long userId) {
        log.debug("Calcul des statistiques pour l'utilisateur {}", userId);

        long totalCount = notificationRepository.countByUtilisateurId(userId);
        long unreadCount = notificationRepository.countByUtilisateurIdAndLueFalse(userId);
        long archivedCount = notificationRepository.countByUtilisateurIdAndArchiveTrue(userId);

        return NotificationStatsDTO.builder()
                .totalNotifications(totalCount)
                .nonLues(unreadCount)
                .archivees(archivedCount)
                .build();
    }

    /**
     * Marquer une notification comme lue
     */
    @Transactional
    public void marquerCommeLu(Long notificationId) {
        log.debug("Marquage de la notification {} comme lue", notificationId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification non trouvée"));

        notification.setLue(true);
        notification.setDateLecture(LocalDateTime.now());
        notificationRepository.save(notification);

        log.info("Notification {} marquée comme lue", notificationId);
    }

    /**
     * Marquer toutes les notifications d'un utilisateur comme lues
     */
    @Transactional
    public void marquerToutCommeLu(Long userId) {
        log.debug("Marquage de toutes les notifications comme lues pour l'utilisateur {}", userId);

        List<Notification> notifications = notificationRepository
                .findByUtilisateurIdAndLueFalse(userId);

        LocalDateTime now = LocalDateTime.now();
        notifications.forEach(n -> {
            n.setLue(true);
            n.setDateLecture(now);
        });

        notificationRepository.saveAll(notifications);
        log.info("{} notifications marquées comme lues pour l'utilisateur {}",
                notifications.size(), userId);
    }

    /**
     * Archiver une notification
     */
    @Transactional
    public void archiver(Long notificationId) {
        log.debug("Archivage de la notification {}", notificationId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification non trouvée"));

        notification.setArchive(true);
        notificationRepository.save(notification);

        log.info("Notification {} archivée", notificationId);
    }

    /**
     * Créer une nouvelle notification
     */
    @Transactional
    public NotificationDTO createNotification(CreateNotificationRequest request) {
        log.debug("Création d'une nouvelle notification pour l'utilisateur {}", request.getUtilisateurId());

        Utilisateur utilisateur = utilisateurRepository.findById(request.getUtilisateurId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        Notification notification = Notification.builder()
                .utilisateur(utilisateur)
                .titre(request.getTitre())
                .contenu(request.getContenu())
                .type(request.getType())
                .lue(false)
                .archive(false)
                .dateCreation(LocalDateTime.now())
                .lienAction(request.getLienAction())
                .priorite(request.getPriorite() != null ? request.getPriorite() : "NORMALE")
                .meta(request.getMeta())
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("Notification créée avec l'ID {}", saved.getId());

        return toDTO(saved);
    }

    /**
     * Créer une notification système pour un événement spécifique
     */
    @Transactional
    public void createSystemNotification(Long userId, String titre, String contenu,
                                         TypeNotification type, String lienAction) {
        CreateNotificationRequest request = CreateNotificationRequest.builder()
                .utilisateurId(userId)
                .titre(titre)
                .contenu(contenu)
                .type(type)
                .lienAction(lienAction)
                .build();

        createNotification(request);
    }

    /**
     * Supprimer les notifications archivées de plus de X jours
     */
    @Transactional
    public void supprimerNotificationsAnciennes(int jours) {
        LocalDateTime dateLimit = LocalDateTime.now().minusDays(jours);
        List<Notification> anciennes = notificationRepository
                .findByArchiveTrueAndDateCreationBefore(dateLimit);

        notificationRepository.deleteAll(anciennes);
        log.info("{} notifications anciennes supprimées", anciennes.size());
    }

    // ===== Méthodes utilitaires =====

    private NotificationDTO toDTO(Notification notification) {
        return NotificationDTO.builder()
                .id(notification.getId())
                .titre(notification.getTitre())
                .contenu(notification.getContenu())
                .type(notification.getType())
                .priorite(notification.getPriorite())
                .lue(notification.getLue())
                .archive(notification.getArchive())
                .dateCreation(notification.getDateCreation())
                .dateLecture(notification.getDateLecture())
                .lienAction(notification.getLienAction())
                .meta(notification.getMeta())
                .utilisateurId(notification.getUtilisateur().getId())
                .utilisateurNom(notification.getUtilisateur().getNomComplet())
                .build();
    }
}
