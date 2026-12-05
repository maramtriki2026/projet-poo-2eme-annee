package classes;

import classes.exceptions.PermisInsuffisantException;
import classes.exceptions.VehiculeIndisponibleException;

/**
 * Partie B.2 - Une mission associe un Chauffeur, un Vehicule et une DateTime.
 */
public class Mission {

    private int id;                 // identifiant en base de données (0 tant que non enregistrée)
    private Chauffeur chauffeur;
    private Vehicule vehicule;
    private DateTime dateTimeMission;

    /**
     * Constructeur sécurisé : il vérifie le permis AVANT d'affecter les attributs.
     * Si verif() lève PermisInsuffisantException, le constructeur s'arrête
     * et l'objet Mission n'est jamais créé.
     */
    public Mission(Chauffeur chauffeur, Vehicule vehicule, DateTime dateTimeMission)
            throws PermisInsuffisantException {
        chauffeur.verif(vehicule); // appel obligatoire de la vérification
        this.chauffeur = chauffeur;
        this.vehicule = vehicule;
        this.dateTimeMission = dateTimeMission;
    }

    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }
    public Chauffeur getChauffeur()        { return chauffeur; }
    public Vehicule getVehicule()          { return vehicule; }
    public DateTime getDateTimeMission()   { return dateTimeMission; }

    /**
     * Règle "un véhicule au maximum une fois par jour".
     * Parcourt les missions déjà validées (les cases null sont ignorées) et lève
     * VehiculeIndisponibleException si le même véhicule est déjà pris le même jour.
     * Méthode statique : elle ne dépend d'aucune mission en particulier.
     */
    public static void verifierDisponibilite(Vehicule v, DateTime date, Mission[] missions)
            throws VehiculeIndisponibleException {
        for (Mission m : missions) {
            if (m != null
                    && m.vehicule.getMatricule().equals(v.getMatricule())
                    && m.dateTimeMission.memeJour(date)) {
                throw new VehiculeIndisponibleException(
                        "Le véhicule " + v.getMatricule() + " est déjà affecté à une mission le " + date.toString().substring(0, 10) + ".");
            }
        }
    }

    @Override
    public String toString() {
        return "Mission du " + dateTimeMission + "\n   Chauffeur : " + chauffeur.getNom() + " " + chauffeur.getPrenom()
                + " (permis " + chauffeur.getPermis() + ")\n   " + vehicule;
    }
}
