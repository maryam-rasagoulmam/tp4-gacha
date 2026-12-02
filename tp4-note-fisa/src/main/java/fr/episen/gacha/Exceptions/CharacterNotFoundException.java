package fr.episen.gacha.Exceptions;

public class CharacterNotFoundException extends RuntimeException {

    public CharacterNotFoundException() {
        super("Personnage introuvable");
    }
}

