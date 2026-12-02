package fr.episen.gacha.Exceptions.Handlers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.episen.gacha.Exceptions.CharacterNotFoundException;
import fr.episen.gacha.model.ErrorDTO;

@RestControllerAdvice
public class CharacterExceptionHandler {

  @ExceptionHandler(CharacterNotFoundException.class)
  public ResponseEntity<ErrorDTO> handleCharacterNotFound(
      CharacterNotFoundException ex) {

    return ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body(new ErrorDTO(
            ex.getMessage(),
            "CHARACTER_NOT_FOUND"));
  }
}
