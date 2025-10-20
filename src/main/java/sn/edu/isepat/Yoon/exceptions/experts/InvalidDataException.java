package sn.edu.isepat.Yoon.exceptions.experts;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception pour données invalides
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidDataException extends RuntimeException {

    private final String fieldName;
    private final Object rejectedValue;

    public InvalidDataException(String fieldName, Object rejectedValue, String message) {
        super(String.format("Donnée invalide pour le champ '%s' avec la valeur '%s' : %s",
                fieldName, rejectedValue, message));
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getRejectedValue() {
        return rejectedValue;
    }
}
