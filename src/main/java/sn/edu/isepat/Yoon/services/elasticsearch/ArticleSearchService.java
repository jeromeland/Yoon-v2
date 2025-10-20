package sn.edu.isepat.Yoon.services.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import co.elastic.clients.json.JsonData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.stereotype.Service;
import sn.edu.isepat.Yoon.elasticsearch.document.ArticleDocument;
import sn.edu.isepat.Yoon.repositories.elasticsearch.ArticleSearchRepository;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleSearchService {

    private final ArticleSearchRepository articleSearchRepository;
    private final ElasticsearchOperations elasticsearchOperations;
    private final ElasticsearchClient elasticsearchClient; //  nouveau client officiel

    // Recherche simple
    public Page<ArticleDocument> searchArticles(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return articleSearchRepository.findAll(pageable);
        }

        NativeQuery searchQuery = NativeQuery.builder()
                .withQuery(q -> q.multiMatch(m -> m
                        .query(query)
                        .fields("numeroArticle^3.0", "titreArticle^2.0", "contenuArticle")
                        .fuzziness("AUTO")))
                .withPageable(pageable)
                .build();

        SearchHits<ArticleDocument> searchHits = elasticsearchOperations.search(searchQuery, ArticleDocument.class);

        List<ArticleDocument> articles = searchHits.stream()
                .map(SearchHit::getContent)
                .toList();

        return new PageImpl<>(articles, pageable, searchHits.getTotalHits());
    }

    // Recherche avancée
    public Page<ArticleDocument> searchArticles(String query, Integer minNiveau, Integer maxNiveau,
                                                Float minScore, Pageable pageable) {
        return advancedSearch(query, minNiveau, maxNiveau, minScore, pageable);
    }

    private Page<ArticleDocument> advancedSearch(String query,
                                                 Integer minNiveau,
                                                 Integer maxNiveau,
                                                 Float minScore,
                                                 Pageable pageable) {
        return null;
    }

    // Recherche avec Highlight
    public List<SearchResultDTO> searchWithHighlighting(String query, int size) {
        HighlightField titleField = new HighlightField("titreArticle");
        HighlightField contentField = new HighlightField("contenuArticle");
        Highlight highlight = new Highlight(List.of(titleField, contentField));

        NativeQuery searchQuery = NativeQuery.builder()
                .withQuery(q -> q.multiMatch(m -> m
                        .query(query)
                        .fields("titreArticle^2.0", "contenuArticle")))
                .withHighlightQuery(new HighlightQuery(highlight, null))
                .withPageable(PageRequest.of(0, size))
                .build();

        SearchHits<ArticleDocument> hits = elasticsearchOperations.search(searchQuery, ArticleDocument.class);

        return hits.stream()
                .map(hit -> SearchResultDTO.builder()
                        .document(hit.getContent())
                        .highlights(hit.getHighlightFields())
                        .score(hit.getScore())
                        .build())
                .toList();
    }

    // Nouvelle autocomplétion (client officiel Elasticsearch)
    public List<String> autocomplete(String prefix, int size) {
        try {
            SearchResponse<ArticleDocument> response = elasticsearchClient.search(s -> s
                            .index("articles") // nom de ton index Elasticsearch
                            .suggest(su -> su
                                    .suggesters("titre-suggest",
                                            sg -> sg
                                                    .prefix(prefix)
                                                    .completion(c -> c
                                                            .field("titreSuggestion") // champ de type completion
                                                            .skipDuplicates(true)
                                                            .size(size)
                                                    )
                                    )
                            ),
                    ArticleDocument.class
            );

            List<Suggestion<ArticleDocument>> suggestions = response.suggest().get("titre-suggest");
            if (suggestions == null) return List.of();

            return suggestions.stream()
                    .flatMap(s -> s.completion().options().stream())
                    .map(opt -> opt.text())
                    .distinct()
                    .limit(size)
                    .toList();

        } catch (IOException e) {
            log.error("Erreur lors de l'autocomplétion : {}", e.getMessage());
            return List.of();
        }
    }

    // Suggestions avec correction orthographique
    public List<String> suggest(String text, int size) {
        try {
            SearchResponse<ArticleDocument> response = elasticsearchClient.search(s -> s
                            .index("articles")
                            .suggest(su -> su
                                    .suggesters("titre-correct",
                                            sg -> sg
                                                    .text(text)
                                                    .phrase(p -> p
                                                            .field("titreArticle.trigram")
                                                            .size(size)
                                                    )
                                    )
                            ),
                    ArticleDocument.class
            );

            List<Suggestion<ArticleDocument>> suggestions = response.suggest().get("titre-correct");
            if (suggestions == null) return List.of();

            return suggestions.stream()
                    .flatMap(s -> s.phrase().options().stream())
                    .map(opt -> opt.text())
                    .distinct()
                    .limit(size)
                    .toList();

        } catch (IOException e) {
            log.error("Erreur lors de la suggestion : {}", e.getMessage());
            return List.of();
        }
    }

    // Recherche par mots-clés
    public Page<ArticleDocument> searchByKeywords(List<String> keywords, Pageable pageable) {
        return articleSearchRepository.findByMotsCles(keywords, pageable);
    }

    // Recherche hiérarchique
    public Page<ArticleDocument> searchInHierarchy(String query, String hierarchiePath, Pageable pageable) {
        return articleSearchRepository.searchInHierarchy(
                query != null ? query : "",
                hierarchiePath,
                pageable
        );
    }
//
//     🔍 Recherche avancée
//    public Page<ArticleDocument> advancedSearch(
//            String query,
//            Integer minNiveau,
//            Integer maxNiveau,
//            Float minScore,
//            Pageable pageable) {
//
//        NativeQuery.NativeQueryBuilder queryBuilder = NativeQuery.builder();
//
//        queryBuilder.withQuery(q -> q.bool(b -> {
//            if (query != null && !query.isEmpty()) {
//                b.must(m -> m.multiMatch(mm -> mm
//                        .query(query)
//                        .fields("titreArticle^2.0", "contenuArticle")
//                        .fuzziness("AUTO")));
//            }
//
//            if (minNiveau != null || maxNiveau != null) {
//                b.filter(f -> f.range(r -> {
//                    r.field("niveauHierarchie");
//                    if (minNiveau != null) r.gte(JsonData.of(minNiveau));
//                    if (maxNiveau != null) r.lte(JsonData.of(maxNiveau));
//                    return r;
//                }));
//            }
//
//            if (minScore != null) {
//                queryBuilder.withMinScore(minScore);
//            }
//
//            return b;
//        }));
//
//        queryBuilder.withPageable(pageable);
//
//        SearchHits<ArticleDocument> hits = elasticsearchOperations.search(queryBuilder.build(), ArticleDocument.class);
//
//        List<ArticleDocument> articles = hits.stream()
//                .map(SearchHit::getContent)
//                .toList();
//
//        return new PageImpl<>(articles, pageable, hits.getTotalHits());
//    }

    // Articles similaires
    public List<ArticleDocument> findSimilarArticles(Long articleId, int size) {
        ArticleDocument referenceArticle = articleSearchRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found: " + articleId));

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.moreLikeThis(mlt -> mlt
                        .fields("titreArticle", "contenuArticle", "motsCles")
                        .like(l -> l.text(referenceArticle.getTitreArticle() + " " +
                                referenceArticle.getContenuArticle()))
                        .minTermFreq(1)
                        .maxQueryTerms(25)
                        .minDocFreq(1)))
                .withPageable(PageRequest.of(0, size + 1))
                .build();

        SearchHits<ArticleDocument> hits = elasticsearchOperations.search(query, ArticleDocument.class);

        return hits.stream()
                .map(SearchHit::getContent)
                .filter(doc -> !doc.getId().equals(articleId))
                .limit(size)
                .toList();
    }

    // Statistiques
    public Map<String, Long> getSearchStatistics() {
        Map<String, Long> stats = new HashMap<>();

        long totalArticles = articleSearchRepository.count();
        stats.put("totalArticles", totalArticles);
        stats.put("indexedArticles", totalArticles);

        NativeQuery contentQuery = NativeQuery.builder()
                .withQuery(q -> q.exists(e -> e.field("contenuArticle")))
                .build();

        long articlesWithContent = elasticsearchOperations.count(contentQuery, ArticleDocument.class);
        stats.put("articlesWithContent", articlesWithContent);

        NativeQuery keywordsQuery = NativeQuery.builder()
                .withQuery(q -> q.exists(e -> e.field("motsCles")))
                .build();

        long articlesWithKeywords = elasticsearchOperations.count(keywordsQuery, ArticleDocument.class);
        stats.put("articlesWithKeywords", articlesWithKeywords);

        return stats;
    }

    // DTO pour résultats avec Highlight
    @lombok.Builder
    @lombok.Data
    public static class SearchResultDTO {
        private ArticleDocument document;
        private Map<String, List<String>> highlights;
        private Float score;

        public String getHighlightedTitle() {
            if (highlights != null && highlights.containsKey("titreArticle")) {
                List<String> titleHighlights = highlights.get("titreArticle");
                if (!titleHighlights.isEmpty()) {
                    return titleHighlights.get(0);
                }
            }
            return document != null ? document.getTitreArticle() : "";
        }

        public String getHighlightedContent() {
            if (highlights != null && highlights.containsKey("contenuArticle")) {
                List<String> contentHighlights = highlights.get("contenuArticle");
                if (!contentHighlights.isEmpty()) {
                    return String.join(" ... ", contentHighlights);
                }
            }
            return document != null && document.getContenuArticle() != null ?
                    truncate(document.getContenuArticle(), 200) : "";
        }

        private String truncate(String text, int maxLength) {
            if (text == null || text.length() <= maxLength) {
                return text;
            }
            return text.substring(0, maxLength) + "...";
        }
    }
}
