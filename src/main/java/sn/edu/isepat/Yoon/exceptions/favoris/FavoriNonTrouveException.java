package sn.edu.isepat.Yoon.exceptions.favoris;

public class FavoriNonTrouveException extends RuntimeException {
    public FavoriNonTrouveException(Long articleId) {
        super("Aucun favori trouvé pour l'article avec l'ID " + articleId);
    }

    public FavoriNonTrouveException(String message) {
        super(message);
    }
}
