package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.FavorisUtilisateur;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavorisUtilisateurRepository extends JpaRepository<FavorisUtilisateur, Long> {

    /**
     * Vérifie si un article est déjà en favori pour un utilisateur
     */
    boolean existsByUtilisateurIdAndArticleId(Long utilisateurId, Long articleId);

    /**
     * Trouve un favori par utilisateur et article
     */
    Optional<FavorisUtilisateur> findByUtilisateurIdAndArticleId(Long utilisateurId, Long articleId);

    /**
     * Compte le nombre de favoris d'un utilisateur
     */
    long countByUtilisateurId(Long utilisateurId);

    /**
     * Liste tous les favoris d'un utilisateur avec pagination
     */
    @Query("SELECT f FROM FavorisUtilisateur f " +
            "LEFT JOIN FETCH f.article " +
            "WHERE f.utilisateur.id = :utilisateurId " +
            "ORDER BY f.dateAjout DESC")
    Page<FavorisUtilisateur> findByUtilisateurIdOrderByDateAjoutDesc(
            @Param("utilisateurId") Long utilisateurId,
            Pageable pageable);

    /**
     * Liste des favoris d'un utilisateur (sans pagination) pour export
     */
    @Query("SELECT f FROM FavorisUtilisateur f " +
            "LEFT JOIN FETCH f.article " +
            "WHERE f.utilisateur.id = :utilisateurId " +
            "ORDER BY f.dateAjout DESC")
    List<FavorisUtilisateur> findAllByUtilisateurIdOrderByDateAjoutDesc(
            @Param("utilisateurId") Long utilisateurId);

    /**
     * Supprime un favori par utilisateur et article
     */
    void deleteByUtilisateurIdAndArticleId(Long utilisateurId, Long articleId);

    /**
     * Recherche dans les favoris d'un utilisateur
     */
    @Query("SELECT f FROM FavorisUtilisateur f " +
            "LEFT JOIN FETCH f.article a " +
            "WHERE f.utilisateur.id = :utilisateurId " +
            "AND (LOWER(a.titreArticle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(a.numeroArticle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(f.tags) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
            "ORDER BY f.dateAjout DESC")
    Page<FavorisUtilisateur> searchFavoris(
            @Param("utilisateurId") Long utilisateurId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    /**
     * Trouve les favoris par tags
     */
    @Query("SELECT f FROM FavorisUtilisateur f " +
            "LEFT JOIN FETCH f.article " +
            "WHERE f.utilisateur.id = :utilisateurId " +
            "AND LOWER(f.tags) LIKE LOWER(CONCAT('%', :tag, '%')) " +
            "ORDER BY f.dateAjout DESC")
    Page<FavorisUtilisateur> findByUtilisateurIdAndTag(
            @Param("utilisateurId") Long utilisateurId,
            @Param("tag") String tag,
            Pageable pageable);
}
