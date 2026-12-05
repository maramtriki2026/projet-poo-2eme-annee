package classes;

import classes.exceptions.PermisInsuffisantException;

/**
 * Partie A.5 + B.1 - Un véhicule : matricule, marque, puissance (chevaux), couleur, tonnage.
 * Règle métier : à partir de 3.5 tonnes, c'est un véhicule de type "poids lourds".
 */
public class Vehicule {

    public static final double SEUIL_POIDS_LOURDS = 3.5; // en tonnes

    private String matricule;
    private String marque;
    private int puissance;   // en chevaux (cv)
    private String couleur;
    private double tonnage;  // en tonnes

    public Vehicule() {
        this("", "", 0, "", 0);
    }

    public Vehicule(String matricule, String marque, int puissance, String couleur, double tonnage) {
        this.matricule = matricule;
        this.marque = marque;
        this.puissance = puissance;
        this.couleur = couleur;
        setTonnage(tonnage); // réutilise le contrôle du setter
    }

    // ---------- Getters / Setters ----------
    public String getMatricule() { return matricule; }
    public String getMarque()    { return marque; }
    public int getPuissance()    { return puissance; }
    public String getCouleur()   { return couleur; }
    public double getTonnage()   { return tonnage; }

    public void setMatricule(String matricule) { this.matricule = matricule; }
    public void setMarque(String marque)       { this.marque = marque; }
    public void setPuissance(int puissance)    { this.puissance = puissance; }
    public void setCouleur(String couleur)     { this.couleur = couleur; }
    public void setTonnage(double tonnage) {
        if (tonnage < 0) {
            throw new IllegalArgumentException("Le tonnage ne peut pas être négatif : " + tonnage);
        }
        this.tonnage = tonnage;
    }

    /** Vrai si le véhicule pèse 3.5 tonnes ou plus. */
    public boolean isPoidsLourd() {
        return tonnage >= SEUIL_POIDS_LOURDS;
    }

    /**
     * Partie B.1 - Méthode "équivalente" côté véhicule : on délègue au chauffeur
     * (la règle est écrite à un seul endroit : Chauffeur.verif).
     */
    public void verif(Chauffeur c) throws PermisInsuffisantException {
        c.verif(this);
    }

    public void affiche() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return "Vehicule " + matricule + " : " + marque + ", " + puissance + " cv, " + couleur + ", "
                + tonnage + " t (" + (isPoidsLourd() ? "poids lourd" : "tourisme") + ")";
    }
}
