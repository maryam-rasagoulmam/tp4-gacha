package fr.episen.gacha.Exceptions.Handlers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.episen.gacha.Exceptions.UserProfileNotFoundException;
import fr.episen.gacha.Exceptions.UsernameAlreadyExistsException;
import fr.episen.gacha.model.ErrorDTO;

@RestControllerAdvice
public class PlayerExceptionHandler {

  @ExceptionHandler(UsernameAlreadyExistsException.class)
  public ResponseEntity<ErrorDTO> handleUsernameAlreadyExists(
      UsernameAlreadyExistsException ex) {

    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(new ErrorDTO(
            "Le nom d'utilisateur existe déjà",
            "USERNAME_ALREADY_EXISTS"));
  }

  @ExceptionHandler(UserProfileNotFoundException.class)
  public ResponseEntity<ErrorDTO> handleUserProfileNotFound(
      UserProfileNotFoundException ex) {

    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(new ErrorDTO(
            "User doesn't exist, are you still logged in ?",
            "USER_NOT_FOUND"));
  }
}
