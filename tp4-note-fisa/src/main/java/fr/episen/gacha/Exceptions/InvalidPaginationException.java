package fr.episen.gacha.Exceptions;

public class InvalidPaginationException extends RuntimeException {

  public InvalidPaginationException(String message) {
    super(message);
  }
}
