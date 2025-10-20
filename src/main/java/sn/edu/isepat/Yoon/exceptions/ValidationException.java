package sn.edu.isepat.Yoon.exceptions;

// ========== Exception de validation ==========
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
