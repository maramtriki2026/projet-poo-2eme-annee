package classes;

import classes.exceptions.DateInvalideException;

/**
 * Partie A.1 - Classe Date : jour, mois, année.
 * Le constructeur paramétré vérifie la validité de la date et lève DateInvalideException sinon.
 * (On va un peu plus loin que le sujet : on tient compte du nombre de jours de chaque mois
 *  et des années bissextiles, donc le 31/02 ou le 29/02/2027 sont refusés.)
 */
public class Date {

    // Attributs privés : l'accès se fait par les getters (encapsulation)
    private int jour;
    private int mois;
    private int annee;

    /** Constructeur sans paramètre : date par défaut 01/01/1970 (toujours valide, donc pas d'exception). */
    public Date() {
        this.jour = 1;
        this.mois = 1;
        this.annee = 1970;
    }

    /** Constructeur paramétré : refuse les dates invalides. */
    public Date(int jour, int mois, int annee) throws DateInvalideException {
        if (!estValide(jour, mois, annee)) {
            throw new DateInvalideException("Date invalide : " + jour + "/" + mois + "/" + annee);
        }
        this.jour = jour;
        this.mois = mois;
        this.annee = annee;
    }

    // ---------- Méthodes utilitaires statiques ----------

    public static boolean estBissextile(int annee) {
        return (annee % 4 == 0 && annee % 100 != 0) || annee % 400 == 0;
    }

    public static int joursDansMois(int mois, int annee) {
        switch (mois) {
            case 2:
                return estBissextile(annee) ? 29 : 28;
            case 4: case 6: case 9: case 11:
                return 30;
            default:
                return 31;
        }
    }

    /** Une date est valide si : année > 0, mois entre 1 et 12, jour entre 1 et le nombre de jours du mois. */
    public static boolean estValide(int jour, int mois, int annee) {
        // L'opérateur && s'arrête dès qu'une condition est fausse : joursDansMois n'est appelé qu'avec un mois correct
        return annee > 0 && mois >= 1 && mois <= 12 && jour >= 1 && jour <= joursDansMois(mois, annee);
    }

    // ---------- Getters ----------
    public int getJour()  { return jour; }
    public int getMois()  { return mois; }
    public int getAnnee() { return annee; }

    /** Modifie la date en une seule fois (on ne peut pas changer jour/mois séparément sans risque d'incohérence). */
    public void setDate(int jour, int mois, int annee) throws DateInvalideException {
        if (!estValide(jour, mois, annee)) {
            throw new DateInvalideException("Date invalide : " + jour + "/" + mois + "/" + annee);
        }
        this.jour = jour;
        this.mois = mois;
        this.annee = annee;
    }

    /** Vrai si les deux objets tombent le même jour (on ignore l'heure : utile pour "un véhicule par jour"). */
    public boolean memeJour(Date autre) {
        return jour == autre.jour && mois == autre.mois && annee == autre.annee;
    }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d", jour, mois, annee);
    }
}
