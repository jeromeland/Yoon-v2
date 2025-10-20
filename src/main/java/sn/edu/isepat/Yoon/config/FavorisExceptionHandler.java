package sn.edu.isepat.Yoon.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import sn.edu.isepat.Yoon.exceptions.favoris.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class FavorisExceptionHandler {

    @ExceptionHandler(LimiteFavorisDepasseeException.class)
    public ResponseEntity<Map<String, Object>> handleLimiteFavorisDepassee(LimiteFavorisDepasseeException ex) {
        log.warn("Limite de favoris dépassée: {}", ex.getMessage());

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", Instant.now());
        errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
        errorResponse.put("error", "Limite dépassée");
        errorResponse.put("message", ex.getMessage());
        errorResponse.put("limite", 200);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(FavoriDejaExistantException.class)
    public ResponseEntity<Map<String, Object>> handleFavoriDejaExistant(FavoriDejaExistantException ex) {
        log.warn("Favori déjà existant: {}", ex.getMessage());

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", Instant.now());
        errorResponse.put("status", HttpStatus.CONFLICT.value());
        errorResponse.put("error", "Conflit");
        errorResponse.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(FavoriNonTrouveException.class)
    public ResponseEntity<Map<String, Object>> handleFavoriNonTrouve(FavoriNonTrouveException ex) {
        log.warn("Favori non trouvé: {}", ex.getMessage());

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", Instant.now());
        errorResponse.put("status", HttpStatus.NOT_FOUND.value());
        errorResponse.put("error", "Non trouvé");
        errorResponse.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(ArticleNonTrouveException.class)
    public ResponseEntity<Map<String, Object>> handleArticleNonTrouve(ArticleNonTrouveException ex) {
        log.warn("Article non trouvé: {}", ex.getMessage());

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", Instant.now());
        errorResponse.put("status", HttpStatus.NOT_FOUND.value());
        errorResponse.put("error", "Non trouvé");
        errorResponse.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
}