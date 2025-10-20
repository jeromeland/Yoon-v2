// ElasticsearchSyncService.java
package sn.edu.isepat.Yoon.services.elasticsearch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.isepat.Yoon.elasticsearch.document.ArticleDocument;
import sn.edu.isepat.Yoon.elasticsearch.document.DomaineJuridiqueDocument;
import sn.edu.isepat.Yoon.elasticsearch.document.DocumentMapper;
import sn.edu.isepat.Yoon.repositories.elasticsearch.ArticleSearchRepository;
import sn.edu.isepat.Yoon.entities.Article;
import sn.edu.isepat.Yoon.entities.DomainesJuridique;
import sn.edu.isepat.Yoon.repositories.ArticleRepository;
import sn.edu.isepat.Yoon.repositories.DomainesJuridiqueRepository;
import sn.edu.isepat.Yoon.repositories.elasticsearch.DomaineJuridiqueSearchRepository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ElasticsearchSyncService {

    private final ArticleRepository articleRepository;
    private final DomainesJuridiqueRepository domaineRepository;
    private final ArticleSearchRepository articleSearchRepository;
    private final DomaineJuridiqueSearchRepository domaineSearchRepository;
    private final DocumentMapper documentMapper;

    // Synchronisation d'un article
    @Async
    public void syncArticle(Long articleId) {
        try {
            Article article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new RuntimeException("Article not found: " + articleId));

            ArticleDocument document = documentMapper.toArticleDocument(article);
            articleSearchRepository.save(document);

            log.info("Article synchronized to Elasticsearch: {}", articleId);
        } catch (Exception e) {
            log.error("Error syncing article {}: {}", articleId, e.getMessage());
        }
    }

    // Synchronisation d'un domaine juridique
    @Async
    public void syncDomaineJuridique(Integer domaineId) {
        try {
            DomainesJuridique domaine = domaineRepository.findById(domaineId)
                    .orElseThrow(() -> new RuntimeException("Domaine not found: " + domaineId));

            DomaineJuridiqueDocument document = documentMapper.toDomaineDocument(domaine);
            domaineSearchRepository.save(document);

            log.info("Domaine synchronized to Elasticsearch: {}", domaineId);
        } catch (Exception e) {
            log.error("Error syncing domaine {}: {}", domaineId, e.getMessage());
        }
    }

    // Synchronisation complète des articles
    @Transactional(readOnly = true)
    public void syncAllArticles() {
        log.info("Starting full articles synchronization...");

        List<Article> articles = articleRepository.findAll();
        List<ArticleDocument> documents = articles.stream()
                .map(documentMapper::toArticleDocument)
                .collect(Collectors.toList());

        articleSearchRepository.saveAll(documents);
        log.info("Synchronized {} articles to Elasticsearch", documents.size());
    }

    // Synchronisation complète des domaines
    @Transactional(readOnly = true)
    public void syncAllDomaines() {
        log.info("Starting full domaines synchronization...");

        List<DomainesJuridique> domaines = domaineRepository.findAll();
        List<DomaineJuridiqueDocument> documents = domaines.stream()
                .map(documentMapper::toDomaineDocument)
                .collect(Collectors.toList());

        domaineSearchRepository.saveAll(documents);
        log.info("Synchronized {} domaines to Elasticsearch", documents.size());
    }

    // Suppression d'un article de l'index
    @Async
    public void deleteArticle(Long articleId) {
        articleSearchRepository.deleteById(articleId);
        log.info("Article deleted from Elasticsearch: {}", articleId);
    }

    // Suppression d'un domaine de l'index
    @Async
    public void deleteDomaine(Integer domaineId) {
        domaineSearchRepository.deleteById(domaineId);
        log.info("Domaine deleted from Elasticsearch: {}", domaineId);
    }

    // Réindexation complète
    public void reindexAll() {
        log.info("Starting full reindexation...");

        // Supprimer les index existants
        articleSearchRepository.deleteAll();
        domaineSearchRepository.deleteAll();

        // Resynchroniser tout
        syncAllArticles();
        syncAllDomaines();

        log.info("Full reindexation completed");
    }
}



