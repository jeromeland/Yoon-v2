package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.ActionUtilisateur;
import sn.edu.isepat.Yoon.enums.TypeAction;

import java.time.Instant;
import java.util.List;

@Repository
public interface ActionUtilisateurRepository extends JpaRepository<ActionUtilisateur, Long> {

    // Compter les actions par type entre deux dates
    @Query("SELECT COUNT(a) FROM ActionUtilisateur a WHERE a.typeAction = :typeAction " +
            "AND a.dateAction BETWEEN :dateDebut AND :dateFin")
    Long countByTypeActionAndDateBetween(
            @Param("typeAction") TypeAction typeAction,
            @Param("dateDebut") Instant dateDebut,
            @Param("dateFin") Instant dateFin
    );

    // Compter les utilisateurs actifs distincts entre deux dates
    @Query("SELECT COUNT(DISTINCT a.utilisateur.id) FROM ActionUtilisateur a " +
            "WHERE a.dateAction BETWEEN :dateDebut AND :dateFin")
    Long countDistinctUtilisateursActifs(
            @Param("dateDebut") Instant dateDebut,
            @Param("dateFin") Instant dateFin
    );

    // Obtenir le temps moyen d'exécution pour un type d'action
    @Query("SELECT AVG(a.tempsExecutionMs) FROM ActionUtilisateur a " +
            "WHERE a.typeAction = :typeAction AND a.tempsExecutionMs IS NOT NULL " +
            "AND a.dateAction BETWEEN :dateDebut AND :dateFin")
    Double getAvgTempsExecution(
            @Param("typeAction") TypeAction typeAction,
            @Param("dateDebut") Instant dateDebut,
            @Param("dateFin") Instant dateFin
    );

    // Obtenir les domaines les plus consultés
    @Query("SELECT a.domaineJuridique.nom, COUNT(a) as consultations " +
            "FROM ActionUtilisateur a " +
            "WHERE a.domaineJuridique IS NOT NULL " +
            "AND a.typeAction = :typeAction " +
            "AND a.dateAction BETWEEN :dateDebut AND :dateFin " +
            "GROUP BY a.domaineJuridique.nom " +
            "ORDER BY consultations DESC")
    List<Object[]> getTopDomaines(
            @Param("typeAction") TypeAction typeAction,
            @Param("dateDebut") Instant dateDebut,
            @Param("dateFin") Instant dateFin
    );

    // Obtenir les textes les plus consultés
    @Query("SELECT a.texteJuridique.titre, COUNT(a) as consultations " +
            "FROM ActionUtilisateur a " +
            "WHERE a.texteJuridique IS NOT NULL " +
            "AND a.typeAction = :typeAction " +
            "AND a.dateAction BETWEEN :dateDebut AND :dateFin " +
            "GROUP BY a.texteJuridique.titre " +
            "ORDER BY consultations DESC")
    List<Object[]> getTopTextes(
            @Param("typeAction") TypeAction typeAction,
            @Param("dateDebut") Instant dateDebut,
            @Param("dateFin") Instant dateFin
    );

    // Obtenir les mots-clés les plus recherchés
    @Query("SELECT a.motsClesRecherche, COUNT(a) as recherches " +
            "FROM ActionUtilisateur a " +
            "WHERE a.motsClesRecherche IS NOT NULL " +
            "AND a.typeAction IN (:typesRecherche) " +
            "AND a.dateAction BETWEEN :dateDebut AND :dateFin " +
            "GROUP BY a.motsClesRecherche " +
            "ORDER BY recherches DESC")
    List<Object[]> getTopMotsCles(
            @Param("typesRecherche") List<TypeAction> typesRecherche,
            @Param("dateDebut") Instant dateDebut,
            @Param("dateFin") Instant dateFin
    );

    // Obtenir les utilisateurs les plus actifs
    @Query("SELECT a.utilisateur.id, a.utilisateur.nom, a.utilisateur.prenom, COUNT(a) as actions " +
            "FROM ActionUtilisateur a " +
            "WHERE a.dateAction BETWEEN :dateDebut AND :dateFin " +
            "GROUP BY a.utilisateur.id, a.utilisateur.nom, a.utilisateur.prenom " +
            "ORDER BY actions DESC")
    List<Object[]> getTopUtilisateurs(
            @Param("dateDebut") Instant dateDebut,
            @Param("dateFin") Instant dateFin
    );

    // Obtenir les actions d'un utilisateur
    List<ActionUtilisateur> findByUtilisateurIdOrderByDateActionDesc(Long utilisateurId);

    // Supprimer les actions anciennes (pour nettoyage)
    void deleteByDateActionBefore(Instant dateLimit);
}
