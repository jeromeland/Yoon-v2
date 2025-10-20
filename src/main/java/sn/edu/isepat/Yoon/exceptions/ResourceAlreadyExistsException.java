package sn.edu.isepat.Yoon.exceptions;

// ========== Exception de ressource déjà existante ==========
public class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }

    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
