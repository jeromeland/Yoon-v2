package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.DocumentConsultation;

import java.util.List;

// ============= DocumentConsultationRepository =============
@Repository
public interface DocumentConsultationRepository extends JpaRepository<DocumentConsultation, Long> {

    // Documents d'une consultation
    List<DocumentConsultation> findByConsultationIdAndSupprimeOrderByDateUploadDesc(
            Long consultationId,
            Boolean supprime
    );

    List<DocumentConsultation> findByConsultationIdOrderByDateUploadDesc(Long consultationId);

    // Documents uploadés par un utilisateur
    List<DocumentConsultation> findByUploadeurIdAndSupprimeOrderByDateUploadDesc(
            Long uploadeurId,
            Boolean supprime
    );

    // Nombre de documents par consultation
    Long countByConsultationIdAndSupprime(Long consultationId, Boolean supprime);

    // Documents confidentiels
    List<DocumentConsultation> findByConsultationIdAndConfidentielAndSupprime(
            Long consultationId,
            Boolean confidentiel,
            Boolean supprime
    );
}
