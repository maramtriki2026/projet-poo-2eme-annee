package app;

import classes.Chauffeur;
import classes.Date;
import classes.DateTime;
import classes.Vehicule;
import classes.exceptions.DateInvalideException;
import classes.exceptions.DateTimeInvalideException;
import classes.exceptions.PermisInsuffisantException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

final class ParcFrame extends JFrame {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final ParcDatabase database;
    private final DefaultTableModel chauffeurTable = tableModel("Nom", "Prénom", "Date de naissance", "CIN", "Permis");
    private final DefaultTableModel vehiculeTable =
            tableModel("Matricule", "Marque", "Puissance (cv)", "Couleur", "Tonnage (t)", "Catégorie");
    private final DefaultTableModel missionTable =
            tableModel("Date", "Heure", "Chauffeur", "Véhicule");
    private final JComboBox<ParcDatabase.ChauffeurRecord> chauffeurChoice = new JComboBox<>();
    private final JComboBox<ParcDatabase.VehiculeRecord> vehiculeChoice = new JComboBox<>();
    private final JLabel status = new JLabel("Prêt");

    ParcFrame(ParcDatabase database) throws SQLException {
        super("Gestion du parc automobile");
        this.database = database;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(900, 600));
        setSize(1100, 720);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Chauffeurs", createChauffeurPanel());
        tabs.addTab("Véhicules", createVehiculePanel());
        tabs.addTab("Missions", createMissionPanel());
        add(tabs, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        add(status, BorderLayout.SOUTH);
        refreshData();
    }

    private JPanel createChauffeurPanel() {
        JTextField nom = new JTextField();
        JTextField prenom = new JTextField();
        JTextField naissance = new JTextField();
        JTextField cin = new JTextField();
        JComboBox<String> permis = new JComboBox<>(new String[] {
                Chauffeur.TOURISME, Chauffeur.POIDS_LOURDS
        });

        JPanel fields = formPanel(
                new String[] { "Nom", "Prénom", "Naissance (jj/mm/aaaa)", "CIN", "Permis" },
                new java.awt.Component[] { nom, prenom, naissance, cin, permis });
        JButton addButton = new JButton("Ajouter le chauffeur");
        addButton.addActionListener(event -> {
            try {
                LocalDate birthDate = parseDate(naissance.getText());
                Chauffeur chauffeur = new Chauffeur(
                        required(nom, "nom"),
                        required(prenom, "prénom"),
                        new Date(birthDate.getDayOfMonth(), birthDate.getMonthValue(), birthDate.getYear()),
                        required(cin, "CIN"),
                        (String) permis.getSelectedItem());
                database.addChauffeur(chauffeur);
                clear(nom, prenom, naissance, cin);
                refreshData();
                showStatus("Chauffeur ajouté.");
            } catch (DateInvalideException | IllegalArgumentException | SQLException e) {
                showError(e);
            }
        });

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(fields, BorderLayout.CENTER);
        top.add(buttonRow(addButton), BorderLayout.SOUTH);
        return listPanel(top, createTable(chauffeurTable));
    }

    private JPanel createVehiculePanel() {
        JTextField matricule = new JTextField();
        JTextField marque = new JTextField();
        JTextField puissance = new JTextField();
        JTextField couleur = new JTextField();
        JTextField tonnage = new JTextField();

        JPanel fields = formPanel(
                new String[] { "Matricule", "Marque", "Puissance (cv)", "Couleur", "Tonnage (t)" },
                new java.awt.Component[] { matricule, marque, puissance, couleur, tonnage });
        JButton addButton = new JButton("Ajouter le véhicule");
        addButton.addActionListener(event -> {
            try {
                Vehicule vehicule = new Vehicule(
                        required(matricule, "matricule"),
                        required(marque, "marque"),
                        Integer.parseInt(required(puissance, "puissance")),
                        required(couleur, "couleur"),
                        Double.parseDouble(required(tonnage, "tonnage")));
                database.addVehicule(vehicule);
                clear(matricule, marque, puissance, couleur, tonnage);
                refreshData();
                showStatus("Véhicule ajouté.");
            } catch (IllegalArgumentException | SQLException e) {
                showError(e);
            }
        });

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(fields, BorderLayout.CENTER);
        top.add(buttonRow(addButton), BorderLayout.SOUTH);
        return listPanel(top, createTable(vehiculeTable));
    }

    private JPanel createMissionPanel() {
        JTextField date = new JTextField(LocalDate.now().format(DATE_FORMAT));
        JTextField time = new JTextField("09:00");
        JPanel fields = formPanel(
                new String[] { "Chauffeur", "Véhicule", "Date (jj/mm/aaaa)", "Heure (hh:mm)" },
                new java.awt.Component[] { chauffeurChoice, vehiculeChoice, date, time });
        JButton addButton = new JButton("Planifier la mission");
        addButton.addActionListener(event -> {
            try {
                ParcDatabase.ChauffeurRecord chauffeur =
                        (ParcDatabase.ChauffeurRecord) chauffeurChoice.getSelectedItem();
                ParcDatabase.VehiculeRecord vehicule =
                        (ParcDatabase.VehiculeRecord) vehiculeChoice.getSelectedItem();
                if (chauffeur == null || vehicule == null) {
                    throw new IllegalArgumentException("Ajoutez d'abord un chauffeur et un véhicule.");
                }

                LocalDate missionDate = parseDate(date.getText());
                LocalTime missionTime = parseTime(time.getText());
                DateTime dateTime = new DateTime(
                        missionDate.getDayOfMonth(),
                        missionDate.getMonthValue(),
                        missionDate.getYear(),
                        missionTime.getHour(),
                        missionTime.getMinute(),
                        0);
                database.addMission(chauffeur, vehicule, dateTime);
                refreshData();
                showStatus("Mission enregistrée.");
            } catch (DateInvalideException | DateTimeInvalideException
                    | PermisInsuffisantException | IllegalArgumentException | SQLException e) {
                showError(e);
            }
        });

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(fields, BorderLayout.CENTER);
        top.add(buttonRow(addButton), BorderLayout.SOUTH);
        return listPanel(top, createTable(missionTable));
    }

    private static JPanel formPanel(String[] labels, java.awt.Component[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Informations"));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        return panel;
    }

    private static JPanel buttonRow(JButton button) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.add(button);
        return panel;
    }

    private static JPanel listPanel(JPanel form, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void refreshData() throws SQLException {
        List<ParcDatabase.ChauffeurRecord> chauffeurs = database.listChauffeurs();
        List<ParcDatabase.VehiculeRecord> vehicules = database.listVehicules();

        chauffeurTable.setRowCount(0);
        chauffeurChoice.removeAllItems();
        for (ParcDatabase.ChauffeurRecord record : chauffeurs) {
            Chauffeur chauffeur = record.chauffeur;
            chauffeurTable.addRow(new Object[] {
                    chauffeur.getNom(),
                    chauffeur.getPrenom(),
                    chauffeur.getDateNaissance(),
                    chauffeur.getCin(),
                    chauffeur.getPermis()
            });
            chauffeurChoice.addItem(record);
        }

        vehiculeTable.setRowCount(0);
        vehiculeChoice.removeAllItems();
        for (ParcDatabase.VehiculeRecord record : vehicules) {
            Vehicule vehicule = record.vehicule;
            vehiculeTable.addRow(new Object[] {
                    vehicule.getMatricule(),
                    vehicule.getMarque(),
                    vehicule.getPuissance(),
                    vehicule.getCouleur(),
                    vehicule.getTonnage(),
                    vehicule.isPoidsLourd() ? "Poids lourd" : "Tourisme"
            });
            vehiculeChoice.addItem(record);
        }

        missionTable.setRowCount(0);
        for (ParcDatabase.MissionRow mission : database.listMissions()) {
            missionTable.addRow(new Object[] {
                    mission.date.format(DATE_FORMAT),
                    mission.heure.format(TIME_FORMAT),
                    mission.chauffeur,
                    mission.vehicule
            });
        }
    }

    private static LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide. Utilisez le format jj/mm/aaaa.");
        }
    }

    private static LocalTime parseTime(String value) {
        try {
            return LocalTime.parse(value.trim(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Heure invalide. Utilisez le format hh:mm (24 heures).");
        }
    }

    private static String required(JTextField field, String label) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Le champ « " + label + " » est obligatoire.");
        }
        return value;
    }

    private static void clear(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private void showError(Exception exception) {
        status.setText("Erreur : " + exception.getMessage());
        JOptionPane.showMessageDialog(this, exception.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showStatus(String message) {
        status.setHorizontalAlignment(SwingConstants.LEFT);
        status.setText(message);
    }
}
