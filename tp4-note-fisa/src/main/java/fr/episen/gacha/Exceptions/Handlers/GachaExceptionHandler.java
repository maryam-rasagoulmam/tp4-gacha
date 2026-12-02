package fr.episen.gacha.Exceptions.Handlers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.episen.gacha.Exceptions.BannerNotActiveException;
import fr.episen.gacha.Exceptions.InsufficientGemsException;
import fr.episen.gacha.Exceptions.InvalidPullCountException;
import fr.episen.gacha.model.ErrorDTO;

@RestControllerAdvice//gestion globale et centralisée des exceptions des Controllers.qui transforme chaque exception métier en réponse conforme au contrat :avec le schéma Error (message + code).
public class GachaExceptionHandler {

  /* Partie 3.2 */
  // count différent de 1 et 10 -> 400 (requête mal formée)
  @ExceptionHandler(InvalidPullCountException.class)
  public ResponseEntity<ErrorDTO> handleInvalidPullCount(InvalidPullCountException ex) {
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(new ErrorDTO(ex.getMessage(), "INVALID_PULL_COUNT"));
  }

  // pas assez de gemmes -> 409 (conflit avec l'état du joueur)
  @ExceptionHandler(InsufficientGemsException.class)
  public ResponseEntity<ErrorDTO> handleInsufficientGems(InsufficientGemsException ex) {
    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(new ErrorDTO("Vous ne possédez pas assez de gemmes", "INSUFFICIENT_GEMS"));
  }

  // bannière inactive -> 409 (conflit avec l'état de la bannière)
  @ExceptionHandler(BannerNotActiveException.class)
  public ResponseEntity<ErrorDTO> handleBannerNotActive(BannerNotActiveException ex) {
    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(new ErrorDTO("Cette bannière n'est pas active", "INACTIVE_BANNER"));
  }
}
