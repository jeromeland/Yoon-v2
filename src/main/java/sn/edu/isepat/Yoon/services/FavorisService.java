package sn.edu.isepat.Yoon.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.dtos.favoris.*;
import sn.edu.isepat.Yoon.entities.Article;
import sn.edu.isepat.Yoon.entities.FavorisUtilisateur;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.exceptions.favoris.*;
import sn.edu.isepat.Yoon.repositories.ArticleRepository;
import sn.edu.isepat.Yoon.repositories.FavorisUtilisateurRepository;
import sn.edu.isepat.Yoon.repositories.UtilisateurRepository;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FavorisService {

    private static final int LIMITE_FAVORIS = 200;

    private final FavorisUtilisateurRepository favorisRepository;
    private final ArticleRepository articleRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Ajoute un article aux favoris
     */
    @Transactional
    public FavoriDTO ajouterFavori(Long utilisateurId, AjouterFavoriRequest request) {
        log.info("Ajout d'un favori pour l'utilisateur {} - Article {}", utilisateurId, request.getArticleId());

        // Vérifier la limite de favoris
        long nombreFavoris = favorisRepository.countByUtilisateurId(utilisateurId);
        if (nombreFavoris >= LIMITE_FAVORIS) {
            log.warn("Limite de favoris atteinte pour l'utilisateur {}: {}", utilisateurId, nombreFavoris);
            throw new LimiteFavorisDepasseeException(nombreFavoris);
        }

        // Vérifier si déjà en favori
        if (favorisRepository.existsByUtilisateurIdAndArticleId(utilisateurId, request.getArticleId())) {
            log.warn("Article {} déjà en favori pour l'utilisateur {}", request.getArticleId(), utilisateurId);
            throw new FavoriDejaExistantException(request.getArticleId());
        }

        // Récupérer l'utilisateur et l'article
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Article article = articleRepository.findById(request.getArticleId())
                .orElseThrow(() -> new ArticleNonTrouveException(request.getArticleId()));

        // Créer le favori
        FavorisUtilisateur favori = FavorisUtilisateur.builder()
                .utilisateur(utilisateur)
                .article(article)
                .notePersonnelle(request.getNotePersonnelle())
                .tags(request.getTags())
                .dateAjout(Instant.now())
                .build();

        favori = favorisRepository.save(favori);
        log.info("Favori ajouté avec succès: ID {}", favori.getId());

        return mapToDTO(favori);
    }

    /**
     * Retire un article des favoris
     */
    @Transactional
    public void retirerFavori(Long utilisateurId, Long articleId) {
        log.info("Suppression du favori pour l'utilisateur {} - Article {}", utilisateurId, articleId);

        if (!favorisRepository.existsByUtilisateurIdAndArticleId(utilisateurId, articleId)) {
            throw new FavoriNonTrouveException(articleId);
        }

        favorisRepository.deleteByUtilisateurIdAndArticleId(utilisateurId, articleId);
        log.info("Favori supprimé avec succès");
    }

    /**
     * Liste tous les favoris d'un utilisateur avec pagination
     */
    public Page<FavoriDTO> listerFavoris(Long utilisateurId, Pageable pageable) {
        log.debug("Récupération des favoris de l'utilisateur {} - Page {}",
                utilisateurId, pageable.getPageNumber());

        Page<FavorisUtilisateur> favoris = favorisRepository
                .findByUtilisateurIdOrderByDateAjoutDesc(utilisateurId, pageable);

        return favoris.map(this::mapToDTO);
    }

    /**
     * Vérifie si un article est en favori
     */
    public boolean estEnFavori(Long utilisateurId, Long articleId) {
        return favorisRepository.existsByUtilisateurIdAndArticleId(utilisateurId, articleId);
    }

    /**
     * Compte le nombre de favoris d'un utilisateur
     */
    public long compterFavoris(Long utilisateurId) {
        return favorisRepository.countByUtilisateurId(utilisateurId);
    }

    /**
     * Met à jour la note personnelle d'un favori
     */
    @Transactional
    public FavoriDTO mettreAJourNote(Long utilisateurId, Long articleId, String notePersonnelle) {
        log.info("Mise à jour de la note du favori - Utilisateur {}, Article {}", utilisateurId, articleId);

        FavorisUtilisateur favori = favorisRepository
                .findByUtilisateurIdAndArticleId(utilisateurId, articleId)
                .orElseThrow(() -> new FavoriNonTrouveException(articleId));

        favori.setNotePersonnelle(notePersonnelle);
        favori = favorisRepository.save(favori);

        log.info("Note mise à jour avec succès");
        return mapToDTO(favori);
    }

    /**
     * Met à jour les tags d'un favori
     */
    @Transactional
    public FavoriDTO mettreAJourTags(Long utilisateurId, Long articleId, String tags) {
        log.info("Mise à jour des tags du favori - Utilisateur {}, Article {}", utilisateurId, articleId);

        FavorisUtilisateur favori = favorisRepository
                .findByUtilisateurIdAndArticleId(utilisateurId, articleId)
                .orElseThrow(() -> new FavoriNonTrouveException(articleId));

        favori.setTags(tags);
        favori = favorisRepository.save(favori);

        log.info("Tags mis à jour avec succès");
        return mapToDTO(favori);
    }

    /**
     * Recherche dans les favoris
     */
    public Page<FavoriDTO> rechercherFavoris(Long utilisateurId, String searchTerm, Pageable pageable) {
        log.debug("Recherche dans les favoris de l'utilisateur {} - Terme: '{}'", utilisateurId, searchTerm);

        Page<FavorisUtilisateur> favoris = favorisRepository
                .searchFavoris(utilisateurId, searchTerm, pageable);

        return favoris.map(this::mapToDTO);
    }

    /**
     * Trouve les favoris par tag
     */
    public Page<FavoriDTO> trouverParTag(Long utilisateurId, String tag, Pageable pageable) {
        log.debug("Recherche des favoris par tag '{}' pour l'utilisateur {}", tag, utilisateurId);

        Page<FavorisUtilisateur> favoris = favorisRepository
                .findByUtilisateurIdAndTag(utilisateurId, tag, pageable);

        return favoris.map(this::mapToDTO);
    }

    /**
     * Exporte tous les favoris d'un utilisateur (sans pagination)
     */
    public List<FavoriDTO> exporterTousFavoris(Long utilisateurId) {
        log.info("Export de tous les favoris de l'utilisateur {}", utilisateurId);

        List<FavorisUtilisateur> favoris = favorisRepository
                .findAllByUtilisateurIdOrderByDateAjoutDesc(utilisateurId);

        return favoris.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mapper: FavorisUtilisateur -> FavoriDTO
     */
    private FavoriDTO mapToDTO(FavorisUtilisateur favori) {
        return FavoriDTO.builder()
                .id(favori.getId())
                .articleId(favori.getArticle().getId())
                .numeroArticle(favori.getArticle().getNumeroArticle())
                .titreArticle(favori.getArticle().getTitreArticle())
                .notePersonnelle(favori.getNotePersonnelle())
                .tags(favori.getTags())
                .dateAjout(favori.getDateAjout())
                .build();
    }
}