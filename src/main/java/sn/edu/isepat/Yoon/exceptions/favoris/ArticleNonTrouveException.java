package sn.edu.isepat.Yoon.exceptions.favoris;

public class ArticleNonTrouveException extends RuntimeException {
    public ArticleNonTrouveException(Long articleId) {
        super("Aucun article trouvé avec l'ID " + articleId);
    }
}
