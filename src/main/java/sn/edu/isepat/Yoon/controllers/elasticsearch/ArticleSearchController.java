package sn.edu.isepat.Yoon.controllers.elasticsearch;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sn.edu.isepat.Yoon.elasticsearch.document.ArticleDocument;
import sn.edu.isepat.Yoon.dtos.elasticsearch.*;
import sn.edu.isepat.Yoon.services.elasticsearch.ArticleSearchService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/search/articles")
@RequiredArgsConstructor
@Validated
@Tag(name = "Article Search", description = "API complète de recherche d'articles juridiques avec Elasticsearch")
@CrossOrigin(origins = "${app.cors.allowed-origins:*}")
public class ArticleSearchController {

    private final ArticleSearchService articleSearchService;

    @GetMapping
    @Operation(
            summary = "Recherche simple d'articles",
            description = "Effectue une recherche textuelle dans les articles juridiques"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recherche effectuée avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres de recherche invalides"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    public ResponseEntity<Page<ArticleDocument>> searchArticles(
            @Parameter(description = "Terme de recherche", example = "droit civil")
            @RequestParam(required = false)
            @Size(max = 500, message = "La requête ne doit pas dépasser 500 caractères")
            String query,
            @PageableDefault(size = 20, sort = "_score") Pageable pageable) {

        log.debug("Recherche simple avec query: '{}', page: {}", query, pageable.getPageNumber());

        try {
            Page<ArticleDocument> results = articleSearchService.searchArticles(query, pageable);

            log.info("Recherche effectuée: {} résultats trouvés", results.getTotalElements());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Erreur lors de la recherche simple: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
//
//    @PostMapping("/advanced")
//    @Operation(
//            summary = "Recherche avancée d'articles",
//            description = "Effectue une recherche avancée avec filtres multiples"
//    )
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200", description = "Recherche effectuée avec succès"),
//            @ApiResponse(responseCode = "400", description = "Requête invalide"),
//            @ApiResponse(responseCode = "500", description = "Erreur serveur")
//    })
//    public ResponseEntity<Page<ArticleDocument>> advancedSearch(
//            @Valid @RequestBody SearchRequest request,
//            @PageableDefault(size = 20, sort = "_score") Pageable pageable) {
//
//        log.debug("Recherche avancée avec requête: {}", request);
//
//        try {
//            // Validation des niveaux
//            if (request.getMinNiveau() != null && request.getMaxNiveau() != null
//                    && request.getMinNiveau() > request.getMaxNiveau()) {
//                return ResponseEntity.badRequest().build();
//            }
//
//            Page<ArticleDocument> results = articleSearchService.searchArticles(
//                    request.getQuery(),
//                    request.getMinNiveau(),
//                    request.getMaxNiveau(),
//                    request.getMinScore(),
//                    pageable
//            );
//
//            log.info("Recherche avancée effectuée: {} résultats", results.getTotalElements());
//            return ResponseEntity.ok(results);
//        } catch (Exception e) {
//            log.error("Erreur lors de la recherche avancée: {}", e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//        }
//    }

    @GetMapping("/highlight")
    @Operation(
            summary = "Recherche avec surlignage",
            description = "Effectue une recherche et retourne les résultats avec les termes recherchés surlignés"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recherche effectuée avec succès",
                    content = @Content(schema = @Schema(implementation = SearchResult.class))),
            @ApiResponse(responseCode = "400", description = "Paramètres invalides")
    })
    public ResponseEntity<List<ArticleSearchService.SearchResultDTO>> searchWithHighlight(
            @Parameter(description = "Terme de recherche", required = true, example = "constitution")
            @RequestParam
            @NotBlank(message = "Le terme de recherche est obligatoire")
            @Size(min = 2, max = 200, message = "Le terme doit contenir entre 2 et 200 caractères")
            String query,

            @Parameter(description = "Nombre de résultats à retourner")
            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100)
            int size) {

        log.debug("Recherche avec highlighting: query='{}', size={}", query, size);

        try {
            List<ArticleSearchService.SearchResultDTO> results = articleSearchService.searchWithHighlighting(query, size);

            log.info("Recherche avec highlighting: {} résultats", results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Erreur lors de la recherche avec highlighting: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/autocomplete")
    @Operation(
            summary = "Autocomplétion",
            description = "Fournit des suggestions d'autocomplétion basées sur les titres d'articles"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Suggestions générées avec succès"),
            @ApiResponse(responseCode = "204", description = "Aucune suggestion trouvée")
    })
    public ResponseEntity<List<String>> autocomplete(
            @Parameter(description = "Préfixe de recherche", required = true, example = "art")
            @RequestParam
            @NotBlank(message = "Le préfixe est obligatoire")
            @Size(min = 1, max = 100)
            String prefix,

            @Parameter(description = "Nombre maximum de suggestions")
            @RequestParam(defaultValue = "10")
            @Min(1) @Max(50)
            int size) {

        log.debug("Autocomplétion pour: '{}'", prefix);

        try {
            List<String> suggestions = articleSearchService.autocomplete(prefix, size);

            if (suggestions.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            log.info("Autocomplétion: {} suggestions trouvées", suggestions.size());
            return ResponseEntity.ok(suggestions);
        } catch (Exception e) {
            log.error("Erreur lors de l'autocomplétion: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/suggest")
    @Operation(
            summary = "Suggestions de recherche",
            description = "Fournit des suggestions de recherche basées sur la similarité et la correction orthographique"
    )
    public ResponseEntity<List<String>> suggest(
            @Parameter(description = "Texte pour suggestion", required = true)
            @RequestParam
            @NotBlank
            @Size(min = 2, max = 200)
            String text,

            @Parameter(description = "Nombre de suggestions")
            @RequestParam(defaultValue = "5")
            @Min(1) @Max(20)
            int size) {

        log.debug("Suggestions pour: '{}'", text);

        try {
            List<String> suggestions = articleSearchService.suggest(text, size);

            if (suggestions.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(suggestions);
        } catch (Exception e) {
            log.error("Erreur lors de la génération de suggestions: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/by-keywords")
    @Operation(
            summary = "Recherche par mots-clés",
            description = "Recherche des articles contenant les mots-clés spécifiés"
    )
    public ResponseEntity<Page<ArticleDocument>> searchByKeywords(
            @Parameter(description = "Liste des mots-clés", required = true)
            @RequestParam
            @Size(min = 1, max = 10, message = "Fournissez entre 1 et 10 mots-clés")
            List<String> keywords,

            @PageableDefault(size = 20) Pageable pageable) {

        log.debug("Recherche par mots-clés: {}", keywords);

        try {
            Page<ArticleDocument> results = articleSearchService.searchByKeywords(keywords, pageable);

            log.info("Recherche par mots-clés: {} résultats", results.getTotalElements());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Erreur lors de la recherche par mots-clés: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/hierarchy/{path}")
    @Operation(
            summary = "Recherche dans une hiérarchie",
            description = "Recherche des articles dans une hiérarchie juridique spécifique"
    )
    public ResponseEntity<Page<ArticleDocument>> searchInHierarchy(
            @Parameter(description = "Chemin hiérarchique", example = "droit/civil/obligations")
            @PathVariable String path,

            @Parameter(description = "Terme de recherche optionnel")
            @RequestParam(required = false) String query,

            @PageableDefault(size = 20) Pageable pageable) {

        log.debug("Recherche dans hiérarchie: path='{}', query='{}'", path, query);

        try {
            // Normaliser le chemin
            String normalizedPath = path.replace("-", "/").toLowerCase();

            Page<ArticleDocument> results = articleSearchService.searchInHierarchy(
                    query, normalizedPath, pageable
            );

            log.info("Recherche hiérarchique: {} résultats dans '{}'",
                    results.getTotalElements(), normalizedPath);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Erreur lors de la recherche hiérarchique: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/similar/{articleId}")
    @Operation(
            summary = "Articles similaires",
            description = "Trouve des articles similaires à un article donné"
    )
    public ResponseEntity<List<ArticleDocument>> findSimilarArticles(
            @Parameter(description = "ID de l'article de référence")
            @PathVariable Long articleId,

            @Parameter(description = "Nombre d'articles similaires à retourner")
            @RequestParam(defaultValue = "5")
            @Min(1) @Max(20)
            int size) {

        log.debug("Recherche d'articles similaires à l'article ID: {}", articleId);

        try {
            List<ArticleDocument> similarArticles = articleSearchService.findSimilarArticles(articleId, size);

            if (similarArticles.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            log.info("Articles similaires: {} trouvés pour l'article {}",
                    similarArticles.size(), articleId);
            return ResponseEntity.ok(similarArticles);
        } catch (Exception e) {
            log.error("Erreur lors de la recherche d'articles similaires: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Statistiques de recherche",
            description = "Retourne des statistiques sur l'index de recherche"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistiques récupérées avec succès"),
            @ApiResponse(responseCode = "500", description = "Erreur lors du calcul des statistiques")
    })
    public ResponseEntity<Map<String, Long>> getStatistics() {
        log.debug("Récupération des statistiques de recherche");

        try {
            Map<String, Long> stats = articleSearchService.getSearchStatistics();

            log.info("Statistiques récupérées: {} métriques", stats.size());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des statistiques: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/export")
    @Operation(
            summary = "Export des résultats de recherche",
            description = "Exporte les résultats de recherche dans différents formats"
    )
    public ResponseEntity<?> exportSearchResults(
            @Valid @RequestBody SearchRequest request,
            @Parameter(description = "Format d'export (CSV, JSON, PDF)")
            @RequestParam(defaultValue = "JSON") String format,
            @PageableDefault(size = 1000) Pageable pageable) {

        log.debug("Export de résultats au format: {}", format);

        // À implémenter selon les besoins d'export
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/health")
    @Operation(
            summary = "État du service de recherche",
            description = "Vérifie l'état de santé du service de recherche Elasticsearch"
    )
    public ResponseEntity<Map<String, String>> healthCheck() {
        try {
            long count = articleSearchService.getSearchStatistics().get("totalArticles");

            return ResponseEntity.ok(Map.of(
                    "status", "UP",
                    "service", "ArticleSearch",
                    "indexedDocuments", String.valueOf(count),
                    "timestamp", String.valueOf(System.currentTimeMillis())
            ));
        } catch (Exception e) {
            log.error("Health check failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", "DOWN",
                            "error", e.getMessage()
                    ));
        }
    }
}