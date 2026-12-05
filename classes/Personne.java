package classes;

import java.time.LocalDate;

/**
 * Partie A.3 - Une personne : nom, prénom, date de naissance (objet de type Date).
 */
public class Personne {

    private String nom;
    private String prenom;
    private Date dateNaissance; // composition : une Personne "possède" une Date

    /** Constructeur non paramétré : valeurs par défaut. */
    public Personne() {
        this("Inconnu", "Inconnu", new Date());
    }

    /** Constructeur paramétré. */
    public Personne(String nom, String prenom, Date dateNaissance) {
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
    }

    // ---------- Getters / Setters ----------
    public String getNom()           { return nom; }
    public String getPrenom()        { return prenom; }
    public Date getDateNaissance()   { return dateNaissance; }
    public void setNom(String nom)       { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setDateNaissance(Date dateNaissance) { this.dateNaissance = dateNaissance; }

    /** Calcule l'âge à partir de la date du jour. */
    public int age() {
        LocalDate aujourdhui = LocalDate.now();
        int age = aujourdhui.getYear() - dateNaissance.getAnnee();
        // Si l'anniversaire de cette année n'est pas encore passé, on retire 1 an
        boolean anniversairePasse =
                aujourdhui.getMonthValue() > dateNaissance.getMois()
                || (aujourdhui.getMonthValue() == dateNaissance.getMois()
                    && aujourdhui.getDayOfMonth() >= dateNaissance.getJour());
        if (!anniversairePasse) {
            age--;
        }
        return age;
    }

    /** Affiche la personne à l'écran. */
    public void affiche() {
        System.out.println(this); // appelle automatiquement toString()
    }

    @Override
    public String toString() {
        return nom + " " + prenom + ", né(e) le " + dateNaissance + " (" + age() + " ans)";
    }
}
