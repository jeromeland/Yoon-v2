package sn.edu.isepat.Yoon.repositories.elasticsearch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Highlight;
import org.springframework.data.elasticsearch.annotations.HighlightField;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.elasticsearch.document.ArticleDocument;

import java.util.List;

@Repository
public interface ArticleSearchRepository extends ElasticsearchRepository<ArticleDocument, Long> {

    // Recherche par numéro d'article
    ArticleDocument findByNumeroArticle(String numeroArticle);

    // Recherche par numéro d'article avec wildcard
    List<ArticleDocument> findByNumeroArticleStartingWith(String prefix);

    // Recherche par niveau de hiérarchie
    Page<ArticleDocument> findByNiveauHierarchieOrderByPositionOrdre(Integer niveau, Pageable pageable);

    // Recherche textuelle avancée avec highlighting
    @Highlight(fields = {
            @HighlightField(name = "titreArticle"),
            @HighlightField(name = "contenuArticle")
    })
    @Query("""
                {
                    "bool": {
                        "should": [
                            {"match": {"numeroArticle": {"query": "?0", "boost": 3}}},
                            {"match": {"titreArticle": {"query": "?0", "boost": 2}}},
                            {"match": {"contenuArticle": {"query": "?0", "fuzziness": "AUTO"}}}
                        ],
                        "minimum_should_match": 1
                    }
                }
            """)
    List<SearchHit<ArticleDocument>> searchWithHighlight(String query, Pageable pageable);

    // Recherche par mots-clés
    @Query("{\"terms\": {\"motsCles\": ?0}}")
    Page<ArticleDocument> findByMotsCles(List<String> motsCles, Pageable pageable);

    // Recherche dans une hiérarchie spécifique
    @Query("""
                {
                    "bool": {
                        "must": [
                            {"multi_match": {"query": "?0", "fields": ["titreArticle^2", "contenuArticle"]}}
                        ],
                        "filter": [
                            {"wildcard": {"hierarchiePath": "?1*"}}
                        ]
                    }
                }
            """)
    Page<ArticleDocument> searchInHierarchy(String query, String hierarchiePath, Pageable pageable);

    // Recherche avec score de pertinence minimum
    @Query("""
                {
                    "function_score": {
                        "query": {
                            "multi_match": {
                                "query": "?0",
                                "fields": ["titreArticle^2", "contenuArticle"],
                                "type": "best_fields"
                            }
                        },
                        "functions": [
                            {
                                "field_value_factor": {
                                    "field": "scoreRelevance",
                                    "factor": 1.2,
                                    "missing": 1
                                }
                            }
                        ],
                        "min_score": ?1
                    }
                }
            """)
    Page<ArticleDocument> searchWithMinScore(String query, float minScore, Pageable pageable);

    // Recherche avancée avec filtres multiples
    @Query("""
                {
                    "bool": {
                        "must": [
                            {"multi_match": {"query": "?0", "fields": ["titreArticle", "contenuArticle"]}}
                        ],
                        "filter": [
                            {"range": {"niveauHierarchie": {"gte": ?1, "lte": ?2}}},
                            {"exists": {"field": "?3"}}
                        ]
                    }
                }
            """)
    Page<ArticleDocument> advancedSearch(String query,
                                         int minNiveau,
                                         int maxNiveau,
                                         String requiredField,
                                         Pageable pageable);
}
