package sn.edu.isepat.Yoon.exceptions;

// ========== Exception de ressource non trouvée ==========
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
