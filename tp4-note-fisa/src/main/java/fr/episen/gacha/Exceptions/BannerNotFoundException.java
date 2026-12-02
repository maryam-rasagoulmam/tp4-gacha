package fr.episen.gacha.Exceptions;

public class BannerNotFoundException extends RuntimeException {

    public BannerNotFoundException() {
        super("Bannière introuvable");
    }
}
