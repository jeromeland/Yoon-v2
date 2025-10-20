package sn.edu.isepat.Yoon.exceptions.favoris;

public class FavoriDejaExistantException extends RuntimeException {
    public FavoriDejaExistantException(Long articleId) {
        super("L'article avec l'ID " + articleId + " est déjà dans vos favoris");
    }
}
