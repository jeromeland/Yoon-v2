package sn.edu.isepat.Yoon.exceptions.experts;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception pour la vérification du barreau
 */
@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class BarreauVerificationException extends RuntimeException {

    private final String numeroBarreau;
    private final String reason;

    public BarreauVerificationException(String numeroBarreau, String reason) {
        super(String.format("Échec de la vérification du numéro de barreau %s : %s", numeroBarreau, reason));
        this.numeroBarreau = numeroBarreau;
        this.reason = reason;
    }

    public String getNumeroBarreau() {
        return numeroBarreau;
    }

    public String getReason() {
        return reason;
    }
}
