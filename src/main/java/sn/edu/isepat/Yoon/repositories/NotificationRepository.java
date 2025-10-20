package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.Notification;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Trouver toutes les notifications d'un utilisateur (paginées)
     */
    Page<Notification> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId, Pageable pageable);

    /**
     * Trouver les notifications non lues d'un utilisateur (triées)
     */
    List<Notification> findByUtilisateurIdAndLueFalseOrderByDateCreationDesc(Long utilisateurId);

    /**
     * Trouver les notifications non lues d'un utilisateur (sans ordre)
     */
    List<Notification> findByUtilisateurIdAndLueFalse(Long utilisateurId);

    /**
     * Trouver les notifications archivées avant une certaine date
     */
    List<Notification> findByArchiveTrueAndDateCreationBefore(LocalDateTime date);

    /**
     * Compter le nombre total de notifications d'un utilisateur
     */
    long countByUtilisateurId(Long utilisateurId);

    /**
     * Compter les notifications non lues d'un utilisateur
     */
    long countByUtilisateurIdAndLueFalse(Long utilisateurId);

    /**
     * Compter les notifications archivées d'un utilisateur
     */
    long countByUtilisateurIdAndArchiveTrue(Long utilisateurId);

    /**
     * Marquer toutes les notifications d'un utilisateur comme lues
     */
    @Modifying
    @Query("UPDATE Notification n SET n.lue = true, n.dateLecture = :dateLecture " +
            "WHERE n.utilisateur.id = :utilisateurId AND n.lue = false")
    void marquerToutCommeLu(@Param("utilisateurId") Long utilisateurId,
                            @Param("dateLecture") LocalDateTime dateLecture);

    /**
     * Supprimer les notifications archivées anciennes
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.archive = true AND n.dateCreation < :dateLimit")
    void supprimerNotificationsArchiveesAvant(@Param("dateLimit") LocalDateTime dateLimit);
}
