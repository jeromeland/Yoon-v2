package sn.edu.isepat.Yoon.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.dtos.favoris.*;
import sn.edu.isepat.Yoon.entities.Utilisateur;
import sn.edu.isepat.Yoon.services.FavorisService;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/favoris")
@RequiredArgsConstructor
@Validated
@Tag(name = "Favoris", description = "Gestion des articles favoris des utilisateurs")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "${app.cors.allowed-origins:*}")
public class FavorisController {

    private final FavorisService favorisService;

    @PostMapping("/{articleId}")
    @Operation(
            summary = "Ajouter un article aux favoris",
            description = "Ajoute un article à la liste des favoris de l'utilisateur connecté (limite: 200 favoris)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Article ajouté aux favoris avec succès"),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou limite atteinte"),
            @ApiResponse(responseCode = "404", description = "Article non trouvé"),
            @ApiResponse(responseCode = "409", description = "Article déjà en favori")
    })
    public ResponseEntity<FavoriResponseDTO> ajouterFavori(
            @Parameter(description = "ID de l'article à ajouter")
            @PathVariable Long articleId,
            @Valid @RequestBody(required = false) AjouterFavoriRequest request,
            Authentication authentication) {

        log.info("Requête d'ajout aux favoris - Article: {}", articleId);

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();

        if (request == null) {
            request = new AjouterFavoriRequest();
        }
        request.setArticleId(articleId);

        FavoriDTO favori = favorisService.ajouterFavori(utilisateur.getId(), request);

        FavoriResponseDTO response = FavoriResponseDTO.builder()
                .success(true)
                .message("Article ajouté aux favoris avec succès")
                .data(favori)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{articleId}")
    @Operation(
            summary = "Retirer un article des favoris",
            description = "Retire un article de la liste des favoris de l'utilisateur connecté"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Article retiré des favoris avec succès"),
            @ApiResponse(responseCode = "404", description = "Favori non trouvé")
    })
    public ResponseEntity<Map<String, String>> retirerFavori(
            @Parameter(description = "ID de l'article à retirer")
            @PathVariable Long articleId,
            Authentication authentication) {

        log.info("Requête de suppression de favori - Article: {}", articleId);

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        favorisService.retirerFavori(utilisateur.getId(), articleId);

        return ResponseEntity.ok(Map.of(
                "success", "true",
                "message", "Article retiré des favoris avec succès"
        ));
    }

    @GetMapping
    @Operation(
            summary = "Liste des favoris",
            description = "Récupère la liste paginée des articles favoris de l'utilisateur connecté"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    public ResponseEntity<Page<FavoriDTO>> listerFavoris(
            @PageableDefault(size = 20, sort = "dateAjout") Pageable pageable,
            Authentication authentication) {

        log.debug("Récupération de la liste des favoris");

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        Page<FavoriDTO> favoris = favorisService.listerFavoris(utilisateur.getId(), pageable);

        return ResponseEntity.ok(favoris);
    }

    @GetMapping("/{articleId}/existe")
    @Operation(
            summary = "Vérifier si un article est en favori",
            description = "Vérifie si un article spécifique est dans les favoris de l'utilisateur"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vérification effectuée")
    })
    public ResponseEntity<Map<String, Boolean>> verifierFavori(
            @Parameter(description = "ID de l'article à vérifier")
            @PathVariable Long articleId,
            Authentication authentication) {

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        boolean estFavori = favorisService.estEnFavori(utilisateur.getId(), articleId);

        return ResponseEntity.ok(Map.of(
                "estFavori", estFavori,
                "articleId", articleId != null
        ));
    }

    @GetMapping("/count")
    @Operation(
            summary = "Nombre de favoris",
            description = "Retourne le nombre total de favoris de l'utilisateur connecté"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comptage effectué")
    })
    public ResponseEntity<Map<String, Object>> compterFavoris(Authentication authentication) {
        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        long count = favorisService.compterFavoris(utilisateur.getId());

        return ResponseEntity.ok(Map.of(
                "count", count,
                "limite", 200,
                "restant", Math.max(0, 200 - count)
        ));
    }

    @PutMapping("/{articleId}/note")
    @Operation(
            summary = "Mettre à jour la note personnelle",
            description = "Met à jour ou ajoute une note personnelle à un article favori"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Note mise à jour avec succès"),
            @ApiResponse(responseCode = "404", description = "Favori non trouvé")
    })
    public ResponseEntity<FavoriResponseDTO> mettreAJourNote(
            @Parameter(description = "ID de l'article")
            @PathVariable Long articleId,
            @Valid @RequestBody UpdateNoteRequest request,
            Authentication authentication) {

        log.info("Mise à jour de la note - Article: {}", articleId);

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        FavoriDTO favori = favorisService.mettreAJourNote(
                utilisateur.getId(),
                articleId,
                request.getNotePersonnelle()
        );

        FavoriResponseDTO response = FavoriResponseDTO.builder()
                .success(true)
                .message("Note mise à jour avec succès")
                .data(favori)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{articleId}/tags")
    @Operation(
            summary = "Mettre à jour les tags",
            description = "Met à jour ou ajoute des tags à un article favori"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tags mis à jour avec succès"),
            @ApiResponse(responseCode = "404", description = "Favori non trouvé")
    })
    public ResponseEntity<FavoriResponseDTO> mettreAJourTags(
            @Parameter(description = "ID de l'article")
            @PathVariable Long articleId,
            @Valid @RequestBody UpdateTagsRequest request,
            Authentication authentication) {

        log.info("Mise à jour des tags - Article: {}", articleId);

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        FavoriDTO favori = favorisService.mettreAJourTags(
                utilisateur.getId(),
                articleId,
                request.getTags()
        );

        FavoriResponseDTO response = FavoriResponseDTO.builder()
                .success(true)
                .message("Tags mis à jour avec succès")
                .data(favori)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Rechercher dans les favoris",
            description = "Recherche dans les favoris par titre, numéro d'article ou tags"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recherche effectuée")
    })
    public ResponseEntity<Page<FavoriDTO>> rechercherFavoris(
            @Parameter(description = "Terme de recherche")
            @RequestParam String query,
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication) {

        log.debug("Recherche dans les favoris: '{}'", query);

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        Page<FavoriDTO> favoris = favorisService.rechercherFavoris(
                utilisateur.getId(),
                query,
                pageable
        );

        return ResponseEntity.ok(favoris);
    }

    @GetMapping("/tag/{tag}")
    @Operation(
            summary = "Favoris par tag",
            description = "Récupère les favoris filtrés par un tag spécifique"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Favoris récupérés")
    })
    public ResponseEntity<Page<FavoriDTO>> favorisParTag(
            @Parameter(description = "Tag à filtrer")
            @PathVariable String tag,
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication) {

        log.debug("Récupération des favoris par tag: '{}'", tag);

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        Page<FavoriDTO> favoris = favorisService.trouverParTag(
                utilisateur.getId(),
                tag,
                pageable
        );

        return ResponseEntity.ok(favoris);
    }

    @GetMapping("/export")
    @Operation(
            summary = "Exporter tous les favoris",
            description = "Exporte tous les favoris de l'utilisateur sans pagination"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Export effectué")
    })
    public ResponseEntity<List<FavoriDTO>> exporterFavoris(Authentication authentication) {
        log.info("Export de tous les favoris");

        Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();
        List<FavoriDTO> favoris = favorisService.exporterTousFavoris(utilisateur.getId());

        return ResponseEntity.ok(favoris);
    }
}