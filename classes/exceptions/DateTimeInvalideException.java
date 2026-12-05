package classes.exceptions;

/**
 * Exception levée quand l'heure, les minutes ou les secondes d'un DateTime sont hors limites
 * (heure 0-23, minute 0-59, seconde 0-59).
 * Le jour/mois/année invalides, eux, lèvent DateInvalideException (voir classe Date).
 */
public class DateTimeInvalideException extends Exception {
    public DateTimeInvalideException(String message) {
        super(message);
    }
}
