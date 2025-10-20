//package sn.edu.isepat.Yoon.dtos.elasticsearch;
//
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import sn.edu.isepat.Yoon.elasticsearch.document.ArticleDocument;
//
//import java.util.List;
//import java.util.Map;
//
//@Data
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//public class SearchResult {
//    private ArticleDocument document;
//    private Map<String, List<String>> highlights;
//    private Float score;
//    private String explanation;
//}


package sn.edu.isepat.Yoon.dtos.elasticsearch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.edu.isepat.Yoon.elasticsearch.document.ArticleDocument;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult {

    private ArticleDocument document;

    private Float score;

    private Map<String, List<String>> highlights;

    private String highlightedTitle;

    private String highlightedContent;

    private List<String> matchedKeywords;

    /**
     * Méthode utilitaire pour obtenir le titre avec highlighting
     */
    public String getDisplayTitle() {
        if (highlightedTitle != null && !highlightedTitle.isEmpty()) {
            return highlightedTitle;
        }
        if (highlights != null && highlights.containsKey("titreArticle")) {
            List<String> titleHighlights = highlights.get("titreArticle");
            if (!titleHighlights.isEmpty()) {
                return titleHighlights.get(0);
            }
        }
        return document != null ? document.getTitreArticle() : "";
    }

    /**
     * Méthode utilitaire pour obtenir le contenu avec highlighting
     */
    public String getDisplayContent() {
        if (highlightedContent != null && !highlightedContent.isEmpty()) {
            return highlightedContent;
        }
        if (highlights != null && highlights.containsKey("contenuArticle")) {
            List<String> contentHighlights = highlights.get("contenuArticle");
            if (!contentHighlights.isEmpty()) {
                return String.join(" ... ", contentHighlights);
            }
        }
        return document != null ? truncateContent(document.getContenuArticle(), 200) : "";
    }

    private String truncateContent(String content, int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }
}
