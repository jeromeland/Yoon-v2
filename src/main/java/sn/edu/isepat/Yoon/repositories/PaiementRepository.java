package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.Paiement;
import sn.edu.isepat.Yoon.enums.StatutPaiement;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

// ============= PaiementRepository =============
@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    // Paiement d'une consultation
    Optional<Paiement> findByConsultationId(Long consultationId);

    // Recherche par transaction ID
    Optional<Paiement> findByTransactionId(String transactionId);

    // Recherche par référence externe
    Optional<Paiement> findByReferenceExterne(String referenceExterne);

    // Paiements par statut
    List<Paiement> findByStatutOrderByDateCreationDesc(StatutPaiement statut);

    // Paiements en attente
    @Query("SELECT p FROM Paiement p WHERE p.statut IN ('EN_ATTENTE', 'INITIE', 'EN_COURS') " +
            "AND p.dateExpiration < :maintenant")
    List<Paiement> findPaiementsExpires(@Param("maintenant") Instant maintenant);

    // Paiements par mode
    List<Paiement> findByModePaiementAndStatut(
            sn.edu.isepat.Yoon.enums.ModePaiement modePaiement,
            StatutPaiement statut
    );

    // Statistiques
    @Query("SELECT SUM(p.montantNet) FROM Paiement p WHERE p.consultation.expert.id = :expertId " +
            "AND p.statut = 'CONFIRME'")
    java.math.BigDecimal getTotalGainsExpert(@Param("expertId")Long expertId);
}
