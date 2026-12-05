package classes.exceptions;

/**
 * Exception levée quand les valeurs (jour, mois, année) ne forment pas une date valide.
 * Elle hérite de Exception : c'est donc une exception "vérifiée" (checked) ;
 * le compilateur oblige à la capturer (try-catch) ou à la déclarer (throws).
 */
public class DateInvalideException extends Exception {
    public DateInvalideException(String message) {
        super(message); // le message sera récupéré avec e.getMessage()
    }
}
