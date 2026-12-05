import classes.Chauffeur;
import classes.Date;
import classes.DateTime;
import classes.Mission;
import classes.Vehicule;
import classes.exceptions.DateInvalideException;
import classes.exceptions.DateTimeInvalideException;
import classes.exceptions.PermisInsuffisantException;
import classes.exceptions.VehiculeIndisponibleException;

public class Main {

    public static void main(String[] args) {
        Chauffeur[] lesChauffeurs = new Chauffeur[4];
        Vehicule[] lesVehicules = new Vehicule[5];

        try {
            lesChauffeurs[0] = new Chauffeur("Ben Salah", "Amine",
                    new Date(12, 4, 1998), "11223344", Chauffeur.TOURISME);
            lesChauffeurs[1] = new Chauffeur("Trabelsi", "Nadia",
                    new Date(3, 9, 1992), "22334455", Chauffeur.POIDS_LOURDS);
            lesChauffeurs[2] = new Chauffeur("Jaziri", "Youssef",
                    new Date(27, 1, 2000), "33445566", Chauffeur.TOURISME);
            lesChauffeurs[3] = new Chauffeur("Maaloul", "Sami",
                    new Date(18, 7, 1989), "44556677", Chauffeur.POIDS_LOURDS);

            lesVehicules[0] = new Vehicule("101 TUN 25", "Peugeot", 90, "Bleu", 1.8);
            lesVehicules[1] = new Vehicule("202 TUN 25", "Renault", 110, "Noir", 2.3);
            lesVehicules[2] = new Vehicule("303 TUN 25", "Volvo", 420, "Blanc", 12.0);
            lesVehicules[3] = new Vehicule("404 TUN 25", "Mercedes", 450, "Rouge", 18.0);
            lesVehicules[4] = new Vehicule("505 TUN 25", "Toyota", 150, "Gris", 2.8);
        } catch (DateInvalideException e) {
            System.out.println("Erreur lors de l'initialisation des dates : " + e.getMessage());
            return;
        }

        Mission[] TMission = new Mission[4];
        DateTime[] datesMissions = new DateTime[4];

        try {
            datesMissions[0] = new DateTime(15, 12, 2026, 8, 30, 0);
            datesMissions[1] = new DateTime(15, 12, 2026, 9, 45, 0);
            datesMissions[2] = new DateTime(16, 12, 2026, 10, 0, 0);
            datesMissions[3] = new DateTime(15, 12, 2026, 14, 15, 0);
        } catch (DateInvalideException e) {
            System.out.println("Erreur de date : " + e.getMessage());
            return;
        } catch (DateTimeInvalideException e) {
            System.out.println("Erreur d'heure : " + e.getMessage());
            return;
        }

        // Mission 1
        try {
            Mission.verifierDisponibilite(lesVehicules[0], datesMissions[0], TMission);
            TMission[0] = new Mission(lesChauffeurs[0], lesVehicules[0], datesMissions[0]);
        } catch (PermisInsuffisantException e) {
            System.out.println("Mission 1 impossible : " + e.getMessage());
        } catch (VehiculeIndisponibleException e) {
            System.out.println("Mission 1 impossible : " + e.getMessage());
            System.out.println("Alternative valide : affectation du véhicule " + lesVehicules[1].getMatricule());
            try {
                Mission.verifierDisponibilite(lesVehicules[1], datesMissions[0], TMission);
                TMission[0] = new Mission(lesChauffeurs[0], lesVehicules[1], datesMissions[0]);
            } catch (PermisInsuffisantException pe) {
                System.out.println(pe.getMessage());
            } catch (VehiculeIndisponibleException ve) {
                System.out.println(ve.getMessage());
            }
        }

        // Mission 2 : le permis poids lourds est compatible.
        try {
            Mission.verifierDisponibilite(lesVehicules[2], datesMissions[1], TMission);
            TMission[1] = new Mission(lesChauffeurs[1], lesVehicules[2], datesMissions[1]);
        } catch (PermisInsuffisantException e) {
            System.out.println("Mission 2 impossible : " + e.getMessage());
        } catch (VehiculeIndisponibleException e) {
            System.out.println("Mission 2 impossible : " + e.getMessage());
        }

        // Mission 3 : tentative incompatible, puis affectation d'une alternative valide.
        try {
            Mission.verifierDisponibilite(lesVehicules[3], datesMissions[2], TMission);
            TMission[2] = new Mission(lesChauffeurs[2], lesVehicules[3], datesMissions[2]);
        } catch (PermisInsuffisantException e) {
            System.out.println("Mission 3 impossible : " + e.getMessage());
            try {
                Mission.verifierDisponibilite(lesVehicules[4], datesMissions[2], TMission);
                TMission[2] = new Mission(lesChauffeurs[2], lesVehicules[4], datesMissions[2]);
                System.out.println("Alternative valide affectée : véhicule " + lesVehicules[4].getMatricule());
            } catch (PermisInsuffisantException pe) {
                System.out.println(pe.getMessage());
            } catch (VehiculeIndisponibleException ve) {
                System.out.println(ve.getMessage());
            }
        } catch (VehiculeIndisponibleException e) {
            System.out.println("Mission 3 impossible : " + e.getMessage());
        }

        // Mission 4 : tentative de réutiliser un véhicule déjà affecté le même jour.
        try {
            Mission.verifierDisponibilite(lesVehicules[2], datesMissions[3], TMission);
            TMission[3] = new Mission(lesChauffeurs[3], lesVehicules[2], datesMissions[3]);
        } catch (PermisInsuffisantException e) {
            System.out.println("Mission 4 impossible : " + e.getMessage());
        } catch (VehiculeIndisponibleException e) {
            System.out.println("Mission 4 impossible : " + e.getMessage());
            System.out.println("Alternative valide : affectation du véhicule " + lesVehicules[3].getMatricule());
            try {
                Mission.verifierDisponibilite(lesVehicules[3], datesMissions[3], TMission);
                TMission[3] = new Mission(lesChauffeurs[3], lesVehicules[3], datesMissions[3]);
            } catch (PermisInsuffisantException pe) {
                System.out.println(pe.getMessage());
            } catch (VehiculeIndisponibleException ve) {
                System.out.println(ve.getMessage());
            }
        }

        System.out.println("\n=== Liste des chauffeurs ===");
        for (Chauffeur chauffeur : lesChauffeurs) {
            chauffeur.affiche();
        }

        System.out.println("\n=== Liste des véhicules ===");
        for (Vehicule vehicule : lesVehicules) {
            vehicule.affiche();
        }

        System.out.println("\n=== Récapitulatif des missions validées ===");
        int nombreMissions = 0;
        for (Mission mission : TMission) {
            if (mission != null) {
                nombreMissions++;
                System.out.println("\n" + mission);
            }
        }
        if (nombreMissions == 0) {
            System.out.println("Aucune mission validée.");
        }

    }
}
