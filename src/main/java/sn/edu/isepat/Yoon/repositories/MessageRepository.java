package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.Message;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

// ============= MessageRepository =============
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Messages d'une consultation
    List<Message> findByConsultationIdAndSupprimeOrderByDateEnvoiAsc(
            Long consultationId,
            Boolean supprime
    );

    List<Message> findByConsultationIdOrderByDateEnvoiAsc(Long consultationId);

    // Messages non lus
    @Query("SELECT COUNT(m) FROM Message m WHERE m.consultation.id = :consultationId " +
            "AND m.lu = false AND m.expediteur.id != :userId AND m.supprime = false")
    Long countMessagesNonLusByConsultation(
            @Param("consultationId") Long consultationId,
            @Param("userId") Long userId
    );

    @Query("SELECT m FROM Message m WHERE m.consultation.id = :consultationId " +
            "AND m.lu = false AND m.expediteur.id != :userId AND m.supprime = false " +
            "ORDER BY m.dateEnvoi ASC")
    List<Message> findMessagesNonLusByConsultation(
            @Param("consultationId") Long consultationId,
            @Param("userId") Long userId
    );

    // Marquer tous les messages comme lus
    @Query("UPDATE Message m SET m.lu = true, m.dateLecture = :dateLecture " +
            "WHERE m.consultation.id = :consultationId " +
            "AND m.expediteur.id != :userId AND m.lu = false")
    void marquerTousCommeLus(
            @Param("consultationId") Long consultationId,
            @Param("userId") Long userId,
            @Param("dateLecture") Instant dateLecture
    );

    // Dernier message d'une consultation
    Optional<Message> findFirstByConsultationIdAndSupprimeOrderByDateEnvoiDesc(
            Long consultationId,
            Boolean supprime
    );

    Long countByConsultationIdAndSupprime(Long id, boolean b);
}
