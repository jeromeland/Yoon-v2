package sn.edu.isepat.Yoon.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception levée lorsqu'une ressource existe déjà dans le système.
 * Retourne un code HTTP 409 (Conflict).
 */
@ResponseStatus(value = HttpStatus.CONFLICT)
public class ResourceAlreadyExistsException extends RuntimeException {

  private String resourceName;
  private String fieldName;
  private Object fieldValue;

  /**
   * Constructeur avec message personnalisé
   */
  public ResourceAlreadyExistsException(String message) {
    super(message);
  }

  /**
   * Constructeur avec message et cause
   */
  public ResourceAlreadyExistsException(String message, Throwable cause) {
    super(message, cause);
  }

  /**
   * Constructeur avec détails de la ressource
   *
   * @param resourceName nom de la ressource (ex: "Utilisateur", "Consultation")
   * @param fieldName nom du champ en conflit (ex: "email", "telephone")
   * @param fieldValue valeur du champ en conflit
   */
  public ResourceAlreadyExistsException(String resourceName, String fieldName, Object fieldValue) {
    super(String.format("%s existe déjà avec %s : '%s'", resourceName, fieldName, fieldValue));
    this.resourceName = resourceName;
    this.fieldName = fieldName;
    this.fieldValue = fieldValue;
  }

  /**
   * Constructeur pour ressource existante sans détails de champ
   */
  public ResourceAlreadyExistsException(String resourceName, Object identifier) {
    super(String.format("%s existe déjà : %s", resourceName, identifier));
    this.resourceName = resourceName;
  }

  public String getResourceName() {
    return resourceName;
  }

  public String getFieldName() {
    return fieldName;
  }

  public Object getFieldValue() {
    return fieldValue;
  }
}