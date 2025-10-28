package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.Evaluation;

import java.util.List;
import java.util.Optional;

// ============= EvaluationRepository =============
@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    // Évaluation d'une consultation
    Optional<Evaluation> findByConsultationId(Long consultationId);

    // Évaluations d'un expert
    Page<Evaluation> findByExpertIdAndVisibleOrderByDateEvaluationDesc(
            Long expertId,
            Boolean visible,
            Pageable pageable
    );

    List<Evaluation> findByExpertIdAndVisible(Long expertId, Boolean visible);

    // Évaluations par évaluateur
    List<Evaluation> findByEvaluateurIdOrderByDateEvaluationDesc(Long evaluateurId);

    // Statistiques
    @Query("SELECT AVG(e.note) FROM Evaluation e WHERE e.expert.id = :expertId AND e.visible = true")
    Double getNoteMoyenneExpert(@Param("expertId") Long expertId);

    @Query("SELECT COUNT(e) FROM Evaluation e WHERE e.expert.id = :expertId AND e.visible = true")
    Long countEvaluationsVisiblesExpert(@Param("expertId") Long expertId);

    // Évaluations signalées
    List<Evaluation> findBySignaleOrderByDateEvaluationDesc(Boolean signale);
}
