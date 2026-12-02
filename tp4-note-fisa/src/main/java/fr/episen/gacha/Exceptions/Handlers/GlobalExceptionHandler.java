package fr.episen.gacha.Exceptions.Handlers;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.episen.gacha.Exceptions.InvalidPaginationException;
import fr.episen.gacha.Exceptions.UnauthorizedException;
import fr.episen.gacha.model.ErrorDTO;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<Map<String, Object>> handleConstraintViolation(
      ConstraintViolationException exception) {

    Map<String, Object> body = new HashMap<>();

    body.put("message", "Invalid request");
    body.put("code", "INVALID_REQUEST");

    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(body);
  }

  @ExceptionHandler(InvalidPaginationException.class)
  public ResponseEntity<ErrorDTO> handleInvalidPagination(
      InvalidPaginationException exception) {

    return ResponseEntity
        .badRequest()
        .body(
            new ErrorDTO()
                .message(exception.getMessage())
                .code("INVALID_PAGINATION"));
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ErrorDTO> handleAuthenticationException(
      AuthenticationException ex) {

    return ResponseEntity
        .status(HttpStatus.UNAUTHORIZED)
        .body(new ErrorDTO(
            "Nom d'utilisateur ou mot de passe incorrect",
            "INVALID_CREDENTIALS"));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidation(
      MethodArgumentNotValidException exception) {

    Map<String, String> errors = new LinkedHashMap<>();

    exception.getBindingResult()
        .getFieldErrors()
        .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("status", HttpStatus.BAD_REQUEST.value());
    body.put("error", "Bad Request");
    body.put("message", "Invalid request");
    body.put("errors", errors);

    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(body);
  }

  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorDTO> handleUnauthorized(
      UnauthorizedException ex) {

    return ResponseEntity
        .status(HttpStatus.UNAUTHORIZED)
        .body(new ErrorDTO(
            ex.getMessage(),
            "UNAUTHORIZED"));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorDTO> handleBadRequest(
      IllegalArgumentException ex) {

    return ResponseEntity
        .badRequest()
        .body(new ErrorDTO(
            ex.getMessage(),
            "INVALID_REQUEST"));
  }
}
