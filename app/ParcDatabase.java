package app;

import classes.Chauffeur;
import classes.Date;
import classes.DateTime;
import classes.Mission;
import classes.Vehicule;
import classes.exceptions.DateInvalideException;
import classes.exceptions.PermisInsuffisantException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

final class ParcDatabase {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/gestion_parc?createDatabaseIfNotExist=true&serverTimezone=UTC";

    private final String url;
    private final String user;
    private final String password;

    ParcDatabase() {
        url = environmentValue("PARC_DB_URL", DEFAULT_URL);
        user = environmentValue("PARC_DB_USER", "root");
        password = environmentValue("PARC_DB_PASSWORD", "");
    }

    private static String environmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    void initialize() throws SQLException {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS chauffeurs ("
                            + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                            + "nom VARCHAR(100) NOT NULL,"
                            + "prenom VARCHAR(100) NOT NULL,"
                            + "date_naissance DATE NOT NULL,"
                            + "cin VARCHAR(30) NOT NULL UNIQUE,"
                            + "permis VARCHAR(30) NOT NULL"
                            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS vehicules ("
                            + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                            + "matricule VARCHAR(30) NOT NULL UNIQUE,"
                            + "marque VARCHAR(100) NOT NULL,"
                            + "puissance INT NOT NULL,"
                            + "couleur VARCHAR(50) NOT NULL,"
                            + "tonnage DECIMAL(8,2) NOT NULL"
                            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS missions ("
                            + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                            + "chauffeur_id INT NOT NULL,"
                            + "vehicule_id INT NOT NULL,"
                            + "date_mission DATE NOT NULL,"
                            + "heure TIME NOT NULL,"
                            + "CONSTRAINT uq_mission_vehicule_jour UNIQUE (vehicule_id, date_mission),"
                            + "CONSTRAINT fk_mission_chauffeur FOREIGN KEY (chauffeur_id) "
                            + "REFERENCES chauffeurs(id),"
                            + "CONSTRAINT fk_mission_vehicule FOREIGN KEY (vehicule_id) "
                            + "REFERENCES vehicules(id)"
                            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
    }

    List<ChauffeurRecord> listChauffeurs() throws SQLException {
        List<ChauffeurRecord> records = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, date_naissance, cin, permis FROM chauffeurs ORDER BY nom, prenom";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                LocalDate birthDate = result.getDate("date_naissance").toLocalDate();
                Date date = createDate(birthDate);
                Chauffeur chauffeur = new Chauffeur(
                        result.getString("nom"),
                        result.getString("prenom"),
                        date,
                        result.getString("cin"),
                        result.getString("permis"));
                records.add(new ChauffeurRecord(result.getInt("id"), chauffeur));
            }
        }
        return records;
    }

    List<VehiculeRecord> listVehicules() throws SQLException {
        List<VehiculeRecord> records = new ArrayList<>();
        String sql = "SELECT id, matricule, marque, puissance, couleur, tonnage FROM vehicules ORDER BY matricule";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Vehicule vehicule = new Vehicule(
                        result.getString("matricule"),
                        result.getString("marque"),
                        result.getInt("puissance"),
                        result.getString("couleur"),
                        result.getDouble("tonnage"));
                records.add(new VehiculeRecord(result.getInt("id"), vehicule));
            }
        }
        return records;
    }

    List<MissionRow> listMissions() throws SQLException {
        List<MissionRow> records = new ArrayList<>();
        String sql = "SELECT m.date_mission, m.heure, c.nom, c.prenom, v.matricule "
                + "FROM missions m "
                + "JOIN chauffeurs c ON c.id = m.chauffeur_id "
                + "JOIN vehicules v ON v.id = m.vehicule_id "
                + "ORDER BY m.date_mission, m.heure";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                records.add(new MissionRow(
                        result.getDate("date_mission").toLocalDate(),
                        result.getTime("heure").toLocalTime(),
                        result.getString("nom") + " " + result.getString("prenom"),
                        result.getString("matricule")));
            }
        }
        return records;
    }

    void addChauffeur(Chauffeur chauffeur) throws SQLException {
        String sql = "INSERT INTO chauffeurs (nom, prenom, date_naissance, cin, permis) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, chauffeur.getNom());
            statement.setString(2, chauffeur.getPrenom());
            statement.setDate(3, java.sql.Date.valueOf(LocalDate.of(
                    chauffeur.getDateNaissance().getAnnee(),
                    chauffeur.getDateNaissance().getMois(),
                    chauffeur.getDateNaissance().getJour())));
            statement.setString(4, chauffeur.getCin());
            statement.setString(5, chauffeur.getPermis());
            statement.executeUpdate();
        }
    }

    void addVehicule(Vehicule vehicule) throws SQLException {
        String sql = "INSERT INTO vehicules (matricule, marque, puissance, couleur, tonnage) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, vehicule.getMatricule());
            statement.setString(2, vehicule.getMarque());
            statement.setInt(3, vehicule.getPuissance());
            statement.setString(4, vehicule.getCouleur());
            statement.setDouble(5, vehicule.getTonnage());
            statement.executeUpdate();
        }
    }

    void addMission(
            ChauffeurRecord chauffeurRecord,
            VehiculeRecord vehiculeRecord,
            DateTime dateTime) throws SQLException, PermisInsuffisantException {
        Chauffeur chauffeur = chauffeurRecord.chauffeur;
        Vehicule vehicule = vehiculeRecord.vehicule;
        new Mission(chauffeur, vehicule, dateTime);

        LocalDate missionDate = LocalDate.of(dateTime.getAnnee(), dateTime.getMois(), dateTime.getJour());
        String availabilitySql = "SELECT COUNT(*) FROM missions WHERE vehicule_id = ? AND date_mission = ?";
        try (Connection connection = connect();
             PreparedStatement availability = connection.prepareStatement(availabilitySql)) {
            availability.setInt(1, vehiculeRecord.id);
            availability.setDate(2, java.sql.Date.valueOf(missionDate));
            try (ResultSet result = availability.executeQuery()) {
                result.next();
                if (result.getInt(1) > 0) {
                    throw new SQLException("Ce véhicule a déjà une mission enregistrée à cette date.");
                }
            }

            String insertSql = "INSERT INTO missions (chauffeur_id, vehicule_id, date_mission, heure) "
                    + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                insert.setInt(1, chauffeurRecord.id);
                insert.setInt(2, vehiculeRecord.id);
                insert.setDate(3, java.sql.Date.valueOf(missionDate));
                insert.setTime(4, java.sql.Time.valueOf(LocalTime.of(
                        dateTime.getHeure(), dateTime.getMinute(), dateTime.getSeconde())));
                insert.executeUpdate();
            }
        }
    }

    private static Date createDate(LocalDate value) throws SQLException {
        try {
            return new Date(value.getDayOfMonth(), value.getMonthValue(), value.getYear());
        } catch (DateInvalideException e) {
            throw new SQLException("Une date de naissance invalide a été trouvée dans la base.", e);
        }
    }

    static final class ChauffeurRecord {
        final int id;
        final Chauffeur chauffeur;

        ChauffeurRecord(int id, Chauffeur chauffeur) {
            this.id = id;
            this.chauffeur = chauffeur;
        }

        @Override
        public String toString() {
            return chauffeur.getNom() + " " + chauffeur.getPrenom() + " — CIN " + chauffeur.getCin();
        }
    }

    static final class VehiculeRecord {
        final int id;
        final Vehicule vehicule;

        VehiculeRecord(int id, Vehicule vehicule) {
            this.id = id;
            this.vehicule = vehicule;
        }

        @Override
        public String toString() {
            return vehicule.getMatricule() + " — " + vehicule.getMarque();
        }
    }

    static final class MissionRow {
        final LocalDate date;
        final LocalTime heure;
        final String chauffeur;
        final String vehicule;

        MissionRow(LocalDate date, LocalTime heure, String chauffeur, String vehicule) {
            this.date = date;
            this.heure = heure;
            this.chauffeur = chauffeur;
            this.vehicule = vehicule;
        }
    }
}
