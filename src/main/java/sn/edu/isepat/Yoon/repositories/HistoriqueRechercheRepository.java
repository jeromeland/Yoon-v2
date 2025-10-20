package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.HistoriqueRecherch;

import java.time.Instant;
import java.util.List;

@Repository
public interface HistoriqueRechercheRepository extends JpaRepository<HistoriqueRecherch, Long> {

    // Récupérer tout l'historique trié par date décroissante (paginé)
    Page<HistoriqueRecherch> findAllByOrderByDateRechercheDesc(Pageable pageable);

    // Rechercher par termes de recherche (paginé)
    Page<HistoriqueRecherch> findByTermesRechercheContainingIgnoreCaseOrderByDateRechercheDesc(
            String terme, Pageable pageable
    );

    // Rechercher par adresse IP
    List<HistoriqueRecherch> findByAdresseIpOrderByDateRechercheDesc(String adresseIp);

    // Rechercher entre deux dates
    List<HistoriqueRecherch> findByDateRechercheBetweenOrderByDateRechercheDesc(
            Instant dateDebut, Instant dateFin
    );

    // Obtenir les termes les plus recherchés
    @Query("SELECT h.termesRecherche, COUNT(h) as compte " +
            "FROM HistoriqueRecherch h " +
            "GROUP BY h.termesRecherche " +
            "ORDER BY compte DESC")
    List<Object[]> findTopTermesRecherches(Pageable pageable);

    // Obtenir les statistiques par jour
    @Query("SELECT DATE(h.dateRecherche) as jour, COUNT(h) as nombre " +
            "FROM HistoriqueRecherch h " +
            "WHERE h.dateRecherche >= :dateDebut " +
            "GROUP BY DATE(h.dateRecherche) " +
            "ORDER BY jour DESC")
    List<Object[]> getStatistiquesParJour(@Param("dateDebut") Instant dateDebut);

    // Supprimer les recherches plus anciennes qu'une certaine date
    void deleteByDateRechercheBefore(Instant date);

    // Compter le nombre total de recherches
    @Query("SELECT COUNT(h) FROM HistoriqueRecherch h")
    Long countTotalRecherches();

    // Moyenne du temps d'exécution
    @Query("SELECT AVG(h.tempsExecutionMs) FROM HistoriqueRecherch h")
    Double getTempsExecutionMoyen();
}