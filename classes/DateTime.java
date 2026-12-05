package classes;

import classes.exceptions.DateInvalideException;
import classes.exceptions.DateTimeInvalideException;

/**
 * Partie A.2 - DateTime hérite de Date et ajoute heure, minute, seconde.
 * Deux exceptions possibles à la construction :
 *  - DateInvalideException     : si jour/mois/année sont faux (levée par le constructeur de Date)
 *  - DateTimeInvalideException : si heure/minute/seconde sont hors limites
 */
public class DateTime extends Date {

    private int heure;
    private int minute;
    private int seconde;

    /** Par défaut : 01/01/1970 00:00:00 */
    public DateTime() {
        super();
        this.heure = 0;
        this.minute = 0;
        this.seconde = 0;
    }

    public DateTime(int jour, int mois, int annee, int heure, int minute, int seconde)
            throws DateInvalideException, DateTimeInvalideException {
        super(jour, mois, annee); // doit être la 1re instruction ; vérifie la partie "date"
        if (heure < 0 || heure > 23 || minute < 0 || minute > 59 || seconde < 0 || seconde > 59) {
            throw new DateTimeInvalideException(
                    "Heure invalide : " + heure + ":" + minute + ":" + seconde + " (attendu 0-23 : 0-59 : 0-59)");
        }
        this.heure = heure;
        this.minute = minute;
        this.seconde = seconde;
    }

    public int getHeure()   { return heure; }
    public int getMinute()  { return minute; }
    public int getSeconde() { return seconde; }

    /** Réutilise le toString de Date (super.toString()) puis ajoute l'heure. */
    @Override
    public String toString() {
        return super.toString() + String.format(" %02d:%02d:%02d", heure, minute, seconde);
    }
}
