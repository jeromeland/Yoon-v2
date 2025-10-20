



package sn.edu.isepat.Yoon.elasticsearch.document;

import org.springframework.stereotype.Component;
import sn.edu.isepat.Yoon.elasticsearch.document.ArticleDocument;
import sn.edu.isepat.Yoon.elasticsearch.document.DomaineJuridiqueDocument;
import sn.edu.isepat.Yoon.entities.Article;
import sn.edu.isepat.Yoon.entities.DomainesJuridique;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DocumentMapper {


     //Convertit une entité Article en ArticleDocument pour Elasticsearch

    public ArticleDocument toArticleDocument(Article article) {
        if (article == null) {
            return null;
        }

        ArticleDocument document = ArticleDocument.builder()
                .id(article.getId())
                .numeroArticle(article.getNumeroArticle())
                .titreArticle(article.getTitreArticle())
                .contenuArticle(article.getContenuArticle())
                .positionOrdre(article.getPositionOrdre())
                .niveauHierarchie(article.getNiveauHierarchie())
                .dateCreation(article.getDateCreation())
                .build();

        // Gestion du parent
        if (article.getParentArticle() != null) {
            document.setParentArticleId(article.getParentArticle().getId());
        }

        // Construction du contenu complet pour la recherche
        String contenuComplet = buildFullContent(article);
        document.setContenuComplet(contenuComplet);

        // Extraction des mots-clés
        List<String> motsCles = extractKeywords(article);
        document.setMotsCles(motsCles);

        // Construction du chemin hiérarchique
        String hierarchiePath = buildHierarchyPath(article);
        document.setHierarchiePath(hierarchiePath);

        return document;
    }


     //Convertit une entité DomainesJuridique en DomaineJuridiqueDocument

    public DomaineJuridiqueDocument toDomaineDocument(DomainesJuridique domaine) {
        if (domaine == null) {
            return null;
        }

        DomaineJuridiqueDocument document = DomaineJuridiqueDocument.builder()
                .id(domaine.getId())
                .nom(domaine.getNom())
                .description(domaine.getDescription())
                .codeDomaine(domaine.getCodeDomaine())
                .icone(domaine.getIcone())
                .ordreAffichage(domaine.getOrdreAffichage())
                .dateCreation(domaine.getDateCreation())
                .build();

        // Gestion du parent
        if (domaine.getParent() != null) {
            document.setParentId(domaine.getParent().getId());
        }

        // Champ pour l'autocomplétion
        document.setNomAutocomplete(domaine.getNom());

        // Construction du chemin hiérarchique
        String hierarchiePath = buildDomaineHierarchyPath(domaine);
        document.setHierarchiePath(hierarchiePath);

        // Suggestion
        document.setSuggest(domaine.getNom());

        return document;
    }


     //Construit le contenu complet pour la recherche textuelle

    private String buildFullContent(Article article) {
        StringBuilder content = new StringBuilder();

        if (article.getNumeroArticle() != null) {
            content.append(article.getNumeroArticle()).append(" ");
        }
        if (article.getTitreArticle() != null) {
            content.append(article.getTitreArticle()).append(" ");
        }
        if (article.getContenuArticle() != null) {
            content.append(article.getContenuArticle());
        }

        return content.toString().trim();
    }


     //Extrait les mots-clés importants de l'article

    private List<String> extractKeywords(Article article) {
        List<String> keywords = new ArrayList<>();

        // Extraction basique des mots-clés du titre
        if (article.getTitreArticle() != null) {
            String[] titleWords = article.getTitreArticle()
                    .toLowerCase()
                    .replaceAll("[^a-zàâäçèéêëîïôùûü\\s]", "")
                    .split("\\s+");

            // Filtrer les mots courts et les mots vides
            keywords.addAll(Arrays.stream(titleWords)
                    .filter(word -> word.length() > 3 && !isStopWord(word))
                    .distinct()
                    .collect(Collectors.toList()));
        }

        // Ajouter le numéro d'article comme mot-clé
        if (article.getNumeroArticle() != null) {
            keywords.add(article.getNumeroArticle().toLowerCase());
        }

        return keywords;
    }


     //Vérifie si un mot est un mot vide (stop word)

    private boolean isStopWord(String word) {
        // Liste simplifiée de mots vides en français
        List<String> stopWords = Arrays.asList(
                "le", "la", "les", "un", "une", "des", "de", "du", "et", "ou",
                "mais", "dans", "sur", "pour", "avec", "sans", "par", "est", "sont"
        );
        return stopWords.contains(word.toLowerCase());
    }


     //Construit le chemin hiérarchique de l'article

    private String buildHierarchyPath(Article article) {
        StringBuilder path = new StringBuilder();
        Article current = article;
        List<String> pathElements = new ArrayList<>();

        while (current != null) {
            pathElements.add(0, current.getNumeroArticle());
            current = current.getParentArticle();
        }

        return "/" + String.join("/", pathElements);
    }


     //Construit le chemin hiérarchique du domaine

    private String buildDomaineHierarchyPath(DomainesJuridique domaine) {
        StringBuilder path = new StringBuilder();
        DomainesJuridique current = domaine;
        List<String> pathElements = new ArrayList<>();

        while (current != null) {
            String element = current.getCodeDomaine() != null ?
                    current.getCodeDomaine() : String.valueOf(current.getId());
            pathElements.add(0, element);
            current = current.getParent();
        }

        return "/" + String.join("/", pathElements);
    }


     //Calcule le score de pertinence d'un article

    private float calculateRelevanceScore(Article article) {
        float score = 1.0f;

        // Les articles de niveau supérieur ont un score plus élevé
        if (article.getNiveauHierarchie() != null) {
            score += (5 - article.getNiveauHierarchie()) * 0.2f;
        }

        // Les articles avec une position d'ordre plus basse sont plus pertinents
        if (article.getPositionOrdre() != null && article.getPositionOrdre() < 10) {
            score += 0.3f;
        }

        // Les articles avec un titre sont plus pertinents
        if (article.getTitreArticle() != null && !article.getTitreArticle().isEmpty()) {
            score += 0.2f;
        }

        return Math.min(score, 2.0f); // Limiter le score maximum à 2.0
  }
}
