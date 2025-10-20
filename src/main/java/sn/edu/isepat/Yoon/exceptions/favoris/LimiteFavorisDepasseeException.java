package sn.edu.isepat.Yoon.exceptions.favoris;

public class LimiteFavorisDepasseeException extends RuntimeException {
    private static final int LIMITE_MAX = 200;

    public LimiteFavorisDepasseeException() {
        super("Vous avez atteint la limite maximale de " + LIMITE_MAX + " favoris");
    }

    public LimiteFavorisDepasseeException(long nombreActuel) {
        super(String.format("Limite de favoris atteinte (%d/%d). Veuillez supprimer des favoris avant d'en ajouter.",
                nombreActuel, LIMITE_MAX));
    }
}


