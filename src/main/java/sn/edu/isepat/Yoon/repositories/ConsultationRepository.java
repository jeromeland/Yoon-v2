package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.*;
import sn.edu.isepat.Yoon.enums.StatutConsultation;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

// ============= ConsultationRepository =============
@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    // Recherche par citoyen
    Page<Consultation> findByCitoyenId(Long citoyenId, Pageable pageable);

    List<Consultation> findByCitoyenIdAndStatut(Long citoyenId, StatutConsultation statut);

    // Recherche par expert
    Page<Consultation> findByExpertId(Long expertId, Pageable pageable);

    List<Consultation> findByExpertIdAndStatut(Long expertId, StatutConsultation statut);

    // Recherche par statut
    Page<Consultation> findByStatut(StatutConsultation statut, Pageable pageable);

    List<Consultation> findByStatutIn(List<StatutConsultation> statuts);

    // Consultations en attente pour un expert
    @Query("SELECT c FROM Consultation c WHERE c.expert.id = :expertId " +
            "AND c.statut = 'DEMANDE' ORDER BY c.dateDemande DESC")
    List<Consultation> findDemandesEnAttenteByExpert(@Param("expertId") Long expertId);

    // Consultations en cours
    @Query("SELECT c FROM Consultation c WHERE c.statut = 'EN_COURS' " +
            "AND (c.citoyen.id = :userId OR c.expert.utilisateur.id = :userId)")
    Optional<Consultation> findConsultationEnCoursByUser(@Param("userId") Long userId);

    // Consultations à venir (avec RDV programmé)
    @Query("SELECT c FROM Consultation c WHERE c.citoyen.id = :citoyenId " +
            "AND c.dateRendezVous > :maintenant " +
            "AND c.statut IN ('ACCEPTEE', 'PAIEMENT_CONFIRME') " +
            "ORDER BY c.dateRendezVous ASC")
    List<Consultation> findConsultationsAVenirByCitoyen(
            @Param("citoyenId") Long citoyenId,
            @Param("maintenant") Instant maintenant
    );

    @Query("SELECT c FROM Consultation c WHERE c.expert.id = :expertId " +
            "AND c.dateRendezVous > :maintenant " +
            "AND c.statut IN ('ACCEPTEE', 'PAIEMENT_CONFIRME') " +
            "ORDER BY c.dateRendezVous ASC")
    List<Consultation> findConsultationsAVenirByExpert(
            @Param("expertId") Long expertId,
            @Param("maintenant") Instant maintenant
    );

    // Historique des consultations
    @Query("SELECT c FROM Consultation c WHERE c.citoyen.id = :citoyenId " +
            "AND c.statut IN ('TERMINEE', 'EVALUEE') " +
            "ORDER BY c.dateFinReelle DESC")
    Page<Consultation> findHistoriqueByCitoyen(@Param("citoyenId") Long citoyenId, Pageable pageable);

    @Query("SELECT c FROM Consultation c WHERE c.expert.id = :expertId " +
            "AND c.statut IN ('TERMINEE', 'EVALUEE') " +
            "ORDER BY c.dateFinReelle DESC")
    Page<Consultation> findHistoriqueByExpert(@Param("expertId") Long expertId, Pageable pageable);

    // Statistiques
    @Query("SELECT COUNT(c) FROM Consultation c WHERE c.expert.id = :expertId " +
            "AND c.statut IN ('TERMINEE', 'EVALUEE')")
    Long countConsultationsTermineesParExpert(@Param("expertId") Long expertId);

    @Query("SELECT COUNT(c) FROM Consultation c WHERE c.citoyen.id = :citoyenId " +
            "AND c.statut IN ('TERMINEE', 'EVALUEE')")
    Long countConsultationsTermineesParCitoyen(@Param("citoyenId") Long citoyenId);

    // Recherche par salle de chat
    Optional<Consultation> findBySalleChatId(String salleChatId);

    // Consultations urgentes non traitées
    @Query("SELECT c FROM Consultation c WHERE c.urgente = true " +
            "AND c.statut = 'DEMANDE' ORDER BY c.dateDemande ASC")
    List<Consultation> findConsultationsUrgentesNonTraitees();
}

