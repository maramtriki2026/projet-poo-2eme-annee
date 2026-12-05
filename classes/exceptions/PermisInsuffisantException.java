package classes.exceptions;

/**
 * Levée quand un chauffeur tente de conduire un véhicule qui exige un permis
 * qu'il ne possède pas (ex. : permis "tourisme" pour un poids lourd).
 */
public class PermisInsuffisantException extends Exception {
    public PermisInsuffisantException(String message) {
        super(message);
    }
}
