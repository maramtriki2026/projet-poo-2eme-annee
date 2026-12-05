package classes;

import classes.exceptions.PermisInsuffisantException;

/**
 * Partie A.4 + B.1 - Un chauffeur est une Personne avec en plus un CIN et un type de permis.
 */
public class Chauffeur extends Personne {

    // Constantes pour éviter de retaper les chaînes (et les fautes de frappe)
    public static final String TOURISME = "tourisme";
    public static final String POIDS_LOURDS = "poids lourds";

    private String cin;
    private String permis;

    public Chauffeur() {
        super();                 // appelle Personne()
        this.cin = "";
        this.permis = TOURISME;
    }

    public Chauffeur(String nom, String prenom, Date dateNaissance, String cin, String permis) {
        super(nom, prenom, dateNaissance); // appelle le constructeur de Personne
        this.cin = cin;
        this.permis = controlerPermis(permis);
    }

    /** Accepte uniquement "tourisme" ou "poids lourds". */
    private static String controlerPermis(String permis) {
        if (!TOURISME.equals(permis) && !POIDS_LOURDS.equals(permis)) {
            throw new IllegalArgumentException(
                    "Type de permis inconnu : " + permis + " (attendu : tourisme ou poids lourds)");
        }
        return permis;
    }

    public String getCin()    { return cin; }
    public String getPermis() { return permis; }
    public void setCin(String cin) { this.cin = cin; }
    public void setPermis(String permis) { this.permis = controlerPermis(permis); }

    /**
     * Partie B.1 - Validation de l'autorisation de conduite.
     * Lève PermisInsuffisantException si le véhicule est un poids lourd
     * et que le chauffeur n'a que le permis "tourisme".
     */
    public void verif(Vehicule v) throws PermisInsuffisantException {
        if (v.isPoidsLourd() && TOURISME.equals(permis)) {
            throw new PermisInsuffisantException(
                    "Le chauffeur " + getNom() + " " + getPrenom() + " (permis " + permis + ") ne peut pas conduire "
                    + "le véhicule " + v.getMatricule() + " (" + v.getTonnage() + " t : poids lourd, permis "
                    + POIDS_LOURDS + " obligatoire).");
        }
    }

    @Override
    public void affiche() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return super.toString() + " | CIN : " + cin + " | permis : " + permis;
    }
}
