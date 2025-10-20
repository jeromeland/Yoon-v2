package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.ExpertJuridique;
import sn.edu.isepat.Yoon.enums.StatutVerification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ExpertJuridiqueRepository extends JpaRepository<ExpertJuridique, Long>, JpaSpecificationExecutor<ExpertJuridique> {

    // Recherche par numéro de barreau
    Optional<ExpertJuridique> findByNumeroBarreau(String numeroBarreau);

    // Vérifier l'existence d'un numéro de barreau
    boolean existsByNumeroBarreau(String numeroBarreau);

    // Recherche par utilisateur
    Optional<ExpertJuridique> findByUtilisateurId(Long utilisateurId);

    // Recherche par email de l'utilisateur
    @Query("SELECT e FROM ExpertJuridique e WHERE e.utilisateur.email = :email")
    Optional<ExpertJuridique> findByUtilisateurEmail(@Param("email") String email);

    // Vérifier si un utilisateur est déjà expert
    boolean existsByUtilisateurId(Long utilisateurId);

    // Recherche des experts actifs et vérifiés
    @Query("SELECT e FROM ExpertJuridique e WHERE e.actif = true AND e.statutVerificationBarreau = :statut")
    Page<ExpertJuridique> findActiveAndVerified(@Param("statut") StatutVerification statut, Pageable pageable);

    // Recherche par spécialité
    @Query("SELECT DISTINCT e FROM ExpertJuridique e JOIN e.specialites s WHERE LOWER(s) LIKE LOWER(CONCAT('%', :specialite, '%')) AND e.actif = true")
    Page<ExpertJuridique> findBySpecialite(@Param("specialite") String specialite, Pageable pageable);

    // Recherche par plusieurs spécialités
    @Query("SELECT DISTINCT e FROM ExpertJuridique e JOIN e.specialites s WHERE s IN :specialites AND e.actif = true")
    Page<ExpertJuridique> findBySpecialitesIn(@Param("specialites") Set<String> specialites, Pageable pageable);

    // Recherche par fourchette de tarifs
    @Query("SELECT e FROM ExpertJuridique e WHERE e.tarifConsultation BETWEEN :min AND :max AND e.actif = true")
    Page<ExpertJuridique> findByTarifBetween(@Param("min") BigDecimal min, @Param("max") BigDecimal max, Pageable pageable);

    // Recherche par expérience minimum
    @Query("SELECT e FROM ExpertJuridique e WHERE e.experienceAnnees >= :minExp AND e.actif = true")
    Page<ExpertJuridique> findByExperienceGreaterThanEqual(@Param("minExp") Integer minExp, Pageable pageable);

    // Recherche par évaluation minimum
    @Query("SELECT e FROM ExpertJuridique e WHERE e.evaluationMoyenne >= :minEval AND e.nombreEvaluations > 0 AND e.actif = true")
    Page<ExpertJuridique> findByEvaluationGreaterThanEqual(@Param("minEval") BigDecimal minEval, Pageable pageable);

    // Recherche par langue
    @Query("SELECT DISTINCT e FROM ExpertJuridique e JOIN e.languesParlees l WHERE LOWER(l) LIKE LOWER(CONCAT('%', :langue, '%')) AND e.actif = true")
    Page<ExpertJuridique> findByLangue(@Param("langue") String langue, Pageable pageable);

    // Recherche par ville (dans l'adresse du cabinet)
    @Query("SELECT e FROM ExpertJuridique e WHERE LOWER(e.cabinetAdresse) LIKE LOWER(CONCAT('%', :ville, '%')) AND e.actif = true")
    Page<ExpertJuridique> findByVille(@Param("ville") String ville, Pageable pageable);

    // Recherche des experts certifiés
    @Query("SELECT e FROM ExpertJuridique e WHERE e.certifie = true AND e.actif = true")
    Page<ExpertJuridique> findCertified(Pageable pageable);

    // Recherche textuelle globale (nom, prénom, spécialités, bio)
    @Query("SELECT DISTINCT e FROM ExpertJuridique e " +
            "LEFT JOIN e.specialites s " +
            "WHERE e.actif = true AND (" +
            "LOWER(e.utilisateur.nom) LIKE LOWER(CONCAT('%', :recherche, '%')) OR " +
            "LOWER(e.utilisateur.prenom) LIKE LOWER(CONCAT('%', :recherche, '%')) OR " +
            "LOWER(e.cabinetNom) LIKE LOWER(CONCAT('%', :recherche, '%')) OR " +
            "LOWER(e.bio) LIKE LOWER(CONCAT('%', :recherche, '%')) OR " +
            "LOWER(s) LIKE LOWER(CONCAT('%', :recherche, '%')))")
    Page<ExpertJuridique> searchGlobal(@Param("recherche") String recherche, Pageable pageable);

    // Recherche complexe avec plusieurs critères
    @Query("SELECT DISTINCT e FROM ExpertJuridique e " +
            "LEFT JOIN e.specialites s " +
            "LEFT JOIN e.languesParlees l " +
            "WHERE e.actif = :actif " +
            "AND (:verifie IS NULL OR e.statutVerificationBarreau = :verifie) " +
            "AND (:certifie IS NULL OR e.certifie = :certifie) " +
            "AND (:specialite IS NULL OR LOWER(s) LIKE LOWER(CONCAT('%', :specialite, '%'))) " +
            "AND (:langue IS NULL OR LOWER(l) LIKE LOWER(CONCAT('%', :langue, '%'))) " +
            "AND (:ville IS NULL OR LOWER(e.cabinetAdresse) LIKE LOWER(CONCAT('%', :ville, '%'))) " +
            "AND (:tarifMin IS NULL OR e.tarifConsultation >= :tarifMin) " +
            "AND (:tarifMax IS NULL OR e.tarifConsultation <= :tarifMax) " +
            "AND (:expMin IS NULL OR e.experienceAnnees >= :expMin) " +
            "AND (:evalMin IS NULL OR e.evaluationMoyenne >= :evalMin)")
    Page<ExpertJuridique> searchWithFilters(
            @Param("actif") Boolean actif,
            @Param("verifie") StatutVerification verifie,
            @Param("certifie") Boolean certifie,
            @Param("specialite") String specialite,
            @Param("langue") String langue,
            @Param("ville") String ville,
            @Param("tarifMin") BigDecimal tarifMin,
            @Param("tarifMax") BigDecimal tarifMax,
            @Param("expMin") Integer expMin,
            @Param("evalMin") BigDecimal evalMin,
            Pageable pageable
    );

    // Top experts par évaluation
    @Query("SELECT e FROM ExpertJuridique e WHERE e.actif = true AND e.certifie = true AND e.nombreEvaluations >= 5 ORDER BY e.evaluationMoyenne DESC")
    List<ExpertJuridique> findTopRatedExperts(Pageable pageable);

    // Experts récemment inscrits
    @Query("SELECT e FROM ExpertJuridique e WHERE e.actif = true ORDER BY e.dateInscription DESC")
    List<ExpertJuridique> findRecentExperts(Pageable pageable);

    // Statistiques
    @Query("SELECT COUNT(e) FROM ExpertJuridique e WHERE e.actif = true AND e.statutVerificationBarreau = 'VERIFIE'")
    Long countActiveVerifiedExperts();

    @Query("SELECT COUNT(e) FROM ExpertJuridique e WHERE e.certifie = true AND e.actif = true")
    Long countCertifiedExperts();

    @Query("SELECT AVG(e.evaluationMoyenne) FROM ExpertJuridique e WHERE e.nombreEvaluations > 0")
    Double getAverageRating();

    // Mise à jour du statut de vérification
    @Modifying
    @Query("UPDATE ExpertJuridique e SET e.statutVerificationBarreau = :statut, e.dateVerificationBarreau = CURRENT_DATE WHERE e.id = :id")
    void updateVerificationStatus(@Param("id") Long id, @Param("statut") StatutVerification statut);

    // Mise à jour de l'évaluation
    @Modifying
    @Query("UPDATE ExpertJuridique e SET e.evaluationMoyenne = :evaluation, e.nombreEvaluations = e.nombreEvaluations + 1 WHERE e.id = :id")
    void updateEvaluation(@Param("id") Long id, @Param("evaluation") BigDecimal evaluation);

    // Incrémenter le nombre de consultations
    @Modifying
    @Query("UPDATE ExpertJuridique e SET e.nombreConsultations = e.nombreConsultations + 1 WHERE e.id = :id")
    void incrementConsultations(@Param("id") Long id);

    // Experts en attente de vérification
    @Query("SELECT e FROM ExpertJuridique e WHERE e.statutVerificationBarreau = 'EN_ATTENTE' ORDER BY e.dateInscription ASC")
    List<ExpertJuridique> findPendingVerification();

    // Recherche des experts par liste d'IDs
    @Query("SELECT e FROM ExpertJuridique e WHERE e.id IN :ids AND e.actif = true")
    List<ExpertJuridique> findByIdsAndActive(@Param("ids") List<Long> ids);
}