package fr.episen.gacha.Exceptions;

public class InvalidPullCountException extends RuntimeException {

    public InvalidPullCountException() {
        super("Le nombre de tirages doit être 1 ou 10");
    }
}
