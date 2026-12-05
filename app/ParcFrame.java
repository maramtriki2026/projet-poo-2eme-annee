package app;

import classes.Chauffeur;
import classes.Date;
import classes.DateTime;
import classes.Vehicule;
import classes.exceptions.DateInvalideException;
import classes.exceptions.DateTimeInvalideException;
import classes.exceptions.PermisInsuffisantException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

final class ParcFrame extends JFrame {

    private static final Color NAVY = new Color(22, 38, 64);
    private static final Color BLUE = new Color(48, 105, 190);
    private static final Color BACKGROUND = new Color(244, 247, 251);
    private static final Color BORDER = new Color(222, 229, 238);
    private static final Color MUTED = new Color(103, 116, 136);
    private static final Color GREEN = new Color(32, 127, 91);
    private static final Color RED = new Color(190, 54, 55);
    private static final Color AMBER = new Color(173, 105, 22);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final ParcDatabase database;
    private final DefaultTableModel chauffeurTable = tableModel("Nom", "Prénom", "Date de naissance", "CIN", "Permis");
    private final DefaultTableModel vehiculeTable =
            tableModel("Matricule", "Marque", "Puissance (cv)", "Couleur", "Tonnage (t)", "Catégorie");
    private final DefaultTableModel missionTable =
            tableModel("Date", "Heure", "Chauffeur", "Véhicule");
    private final DefaultTableModel calendarVehicleTable =
            tableModel("Véhicule", "Disponibilité", "Mission", "Chauffeur");
    private final DefaultTableModel calendarChauffeurTable =
            tableModel("Chauffeur", "Missions prévues");
    private final JComboBox<ParcDatabase.ChauffeurRecord> chauffeurChoice = new JComboBox<>();
    private final JComboBox<ParcDatabase.VehiculeRecord> vehiculeChoice = new JComboBox<>();
    private final JLabel status = new JLabel("Prêt");
    private final JLabel chauffeurCount = new JLabel("0");
    private final JLabel vehiculeCount = new JLabel("0");
    private final JLabel missionCount = new JLabel("0");
    private final JLabel calendarMonthLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel calendarSelectedDateLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel calendarGrid = new JPanel(new GridLayout(0, 7, 6, 6));
    private YearMonth displayedMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();

    ParcFrame(ParcDatabase database) throws SQLException {
        super("Parc Auto | Gestion du parc automobile");
        this.database = database;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 680));
        setSize(1180, 790);
        setLocationRelativeTo(null);

        styleDefaults();
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BACKGROUND);
        content.add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tabs.setBackground(Color.WHITE);
        tabs.setBorder(BorderFactory.createEmptyBorder(0, 18, 12, 18));
        tabs.addTab("Chauffeurs", createChauffeurPanel());
        tabs.addTab("Véhicules", createVehiculePanel());
        tabs.addTab("Missions", createMissionPanel());
        tabs.addTab("Calendrier", createCalendarPanel());
        content.add(tabs, BorderLayout.CENTER);

        status.setOpaque(true);
        status.setBackground(Color.WHITE);
        status.setForeground(MUTED);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
                BorderFactory.createEmptyBorder(10, 22, 10, 22)));
        content.add(status, BorderLayout.SOUTH);
        setContentPane(content);
        refreshData();
    }

    private static void styleDefaults() {
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        UIManager.put("TabbedPane.focus", new Color(220, 230, 244));
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("Table.selectionBackground", new Color(222, 235, 252));
        UIManager.put("Table.selectionForeground", NAVY);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(24, 0));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 5));
        titleBlock.setOpaque(false);
        JLabel title = new JLabel("PARC AUTO");
        title.setForeground(Color.WHITE);
        title.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 24));
        JLabel subtitle = new JLabel("Gestion des chauffeurs, véhicules et missions");
        subtitle.setForeground(new Color(197, 210, 230));
        subtitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        titleBlock.add(title);
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.WEST);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 10, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("CHAUFFEURS", chauffeurCount));
        metrics.add(metricCard("VÉHICULES", vehiculeCount));
        metrics.add(metricCard("MISSIONS", missionCount));
        header.add(metrics, BorderLayout.EAST);
        return header;
    }

    private static JPanel metricCard(String label, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(new Color(36, 55, 84));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(58, 77, 106)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        value.setForeground(Color.WHITE);
        value.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));
        JLabel caption = new JLabel(label);
        caption.setForeground(new Color(197, 210, 230));
        caption.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 10));
        card.add(caption, BorderLayout.CENTER);
        card.add(value, BorderLayout.EAST);
        return card;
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

    private JPanel createCalendarPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));

        JButton previousMonth = new JButton("‹");
        JButton nextMonth = new JButton("›");
        JButton today = new JButton("Aujourd'hui");
        styleCalendarNavigationButton(previousMonth);
        styleCalendarNavigationButton(nextMonth);
        today.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        today.setForeground(BLUE);
        today.setBackground(new Color(239, 245, 253));
        today.setFocusPainted(false);
        today.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        today.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        previousMonth.addActionListener(event -> changeCalendarMonth(-1));
        nextMonth.addActionListener(event -> changeCalendarMonth(1));
        today.addActionListener(event -> {
            selectedDate = LocalDate.now();
            displayedMonth = YearMonth.from(selectedDate);
            refreshDataSafely();
        });

        JPanel navigation = new JPanel(new BorderLayout(12, 0));
        navigation.setBackground(Color.WHITE);
        navigation.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        calendarMonthLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));
        calendarMonthLabel.setForeground(NAVY);
        calendarSelectedDateLabel.setForeground(MUTED);
        navigation.add(previousMonth, BorderLayout.WEST);
        navigation.add(calendarMonthLabel, BorderLayout.CENTER);
        JPanel navigationActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navigationActions.setOpaque(false);
        navigationActions.add(today);
        navigationActions.add(nextMonth);
        navigation.add(navigationActions, BorderLayout.EAST);

        calendarGrid.setBackground(BACKGROUND);
        JPanel calendarArea = new JPanel(new BorderLayout(0, 8));
        calendarArea.setOpaque(false);
        calendarArea.add(navigation, BorderLayout.NORTH);
        calendarArea.add(calendarGrid, BorderLayout.CENTER);
        JPanel calendarFooter = new JPanel(new BorderLayout(12, 0));
        calendarFooter.setOpaque(false);
        calendarSelectedDateLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        calendarSelectedDateLabel.setForeground(NAVY);
        JPanel footerNotes = new JPanel(new GridLayout(2, 1, 0, 3));
        footerNotes.setOpaque(false);
        JLabel legend = new JLabel(
                "<html><font color='#" + toHex(BLUE) + "'>■</font> Sélection"
                        + "&nbsp;&nbsp; <font color='#" + toHex(AMBER)
                        + "'>■</font> Aujourd'hui</html>");
        legend.setHorizontalAlignment(SwingConstants.RIGHT);
        legend.setForeground(MUTED);
        legend.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
        JLabel availabilityNote = new JLabel("Chauffeurs : missions affichées sans blocage.");
        availabilityNote.setHorizontalAlignment(SwingConstants.RIGHT);
        availabilityNote.setForeground(MUTED);
        availabilityNote.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10));
        footerNotes.add(legend);
        footerNotes.add(availabilityNote);
        calendarFooter.add(calendarSelectedDateLabel, BorderLayout.WEST);
        calendarFooter.add(footerNotes, BorderLayout.EAST);
        calendarArea.add(calendarFooter, BorderLayout.SOUTH);

        JTable vehicleAvailability = createTable(calendarVehicleTable);
        vehicleAvailability.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setFont(getFont().deriveFont(java.awt.Font.BOLD));
                if (!selected) {
                    boolean available = "Disponible".equals(value);
                    setForeground(available ? GREEN : RED);
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 251, 253));
                }
                return this;
            }
        });
        JTable chauffeurMissions = createTable(calendarChauffeurTable);
        JSplitPane details = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                calendarDetailPanel("Disponibilité des véhicules", vehicleAvailability),
                calendarDetailPanel("Chauffeurs — missions prévues", chauffeurMissions));
        details.setResizeWeight(0.5);
        details.setBorder(BorderFactory.createEmptyBorder());
        details.setOpaque(false);
        details.setPreferredSize(new Dimension(0, 190));

        panel.add(calendarArea, BorderLayout.CENTER);
        panel.add(details, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel calendarDetailPanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel heading = new JLabel(title);
        heading.setForeground(NAVY);
        heading.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        panel.add(heading, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private static void styleCalendarNavigationButton(JButton button) {
        button.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        button.setForeground(NAVY);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(42, 38));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void changeCalendarMonth(int offset) {
        displayedMonth = displayedMonth.plusMonths(offset);
        int dayOfMonth = Math.min(selectedDate.getDayOfMonth(), displayedMonth.lengthOfMonth());
        selectedDate = displayedMonth.atDay(dayOfMonth);
        refreshDataSafely();
    }

    private void refreshDataSafely() {
        try {
            refreshData();
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void updateCalendar(
            List<ParcDatabase.ChauffeurRecord> chauffeurs,
            List<ParcDatabase.VehiculeRecord> vehicules,
            List<ParcDatabase.MissionRow> missions) {
        Map<LocalDate, List<ParcDatabase.MissionRow>> missionsByDate = new HashMap<>();
        for (ParcDatabase.MissionRow mission : missions) {
            missionsByDate.computeIfAbsent(mission.date, ignored -> new ArrayList<>()).add(mission);
        }

        calendarGrid.removeAll();
        String[] weekdays = { "Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim" };
        for (String weekday : weekdays) {
            JLabel label = new JLabel(weekday, SwingConstants.CENTER);
            label.setForeground(MUTED);
            label.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
            calendarGrid.add(label);
        }

        calendarMonthLabel.setText(displayedMonth.format(
                DateTimeFormatter.ofPattern("MMMM uuuu", java.util.Locale.FRENCH)));
        String selectedDayLabel = selectedDate.format(
                DateTimeFormatter.ofPattern("EEEE d MMMM uuuu", java.util.Locale.FRENCH));
        calendarSelectedDateLabel.setText(
                selectedDayLabel.substring(0, 1).toUpperCase(java.util.Locale.FRENCH)
                        + selectedDayLabel.substring(1));

        int leadingDays = displayedMonth.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < leadingDays; i++) {
            calendarGrid.add(new JLabel());
        }

        for (int day = 1; day <= displayedMonth.lengthOfMonth(); day++) {
            LocalDate date = displayedMonth.atDay(day);
            List<ParcDatabase.MissionRow> dayMissions =
                    missionsByDate.getOrDefault(date, java.util.Collections.emptyList());
            long bookedVehicles = dayMissions.stream()
                    .map(mission -> mission.vehicule)
                    .distinct()
                    .count();
            int unavailableVehicles = (int) bookedVehicles;
            int availableVehicles = vehicules.size() - unavailableVehicles;
            long chauffeursWithMissions = dayMissions.stream()
                    .map(mission -> mission.chauffeur)
                    .distinct()
                    .count();

            JButton dayButton = new JButton(
                    "<html><div style='text-align:left'><b style='font-size:14pt'>"
                            + String.format("%02d", day)
                            + "</b><br><font color='#" + toHex(GREEN) + "'>"
                            + availableVehicles + " disponible(s)</font><br><font color='#"
                            + toHex(unavailableVehicles > 0 ? RED : MUTED) + "'>"
                            + unavailableVehicles + " indisponible(s)</font></div></html>");
            dayButton.setHorizontalAlignment(SwingConstants.LEFT);
            dayButton.setVerticalAlignment(SwingConstants.CENTER);
            dayButton.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
            boolean isSelected = date.equals(selectedDate);
            boolean isToday = date.equals(LocalDate.now());
            Color cellBackground = isSelected
                    ? new Color(232, 241, 253)
                    : (unavailableVehicles > 0
                            ? new Color(255, 246, 246)
                            : (date.getDayOfWeek().getValue() >= 6 ? new Color(249, 250, 252) : Color.WHITE));
            Color outline = isSelected ? BLUE : (isToday ? AMBER : BORDER);
            dayButton.setBackground(cellBackground);
            dayButton.setForeground(NAVY);
            dayButton.setMargin(new java.awt.Insets(7, 8, 7, 5));
            dayButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(outline, isSelected || isToday ? 2 : 1),
                    BorderFactory.createEmptyBorder(3, 5, 3, 3)));
            dayButton.setFocusPainted(false);
            dayButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            dayButton.setToolTipText(
                    availableVehicles + " véhicule(s) disponible(s), "
                            + unavailableVehicles + " véhicule(s) indisponible(s), "
                            + dayMissions.size() + " mission(s) planifiée(s), "
                            + chauffeursWithMissions + " chauffeur(s) avec mission.");
            dayButton.addActionListener(event -> {
                selectedDate = date;
                refreshDataSafely();
            });
            calendarGrid.add(dayButton);
        }

        List<ParcDatabase.MissionRow> selectedDayMissions =
                missionsByDate.getOrDefault(selectedDate, java.util.Collections.emptyList());
        calendarVehicleTable.setRowCount(0);
        for (ParcDatabase.VehiculeRecord record : vehicules) {
            ParcDatabase.MissionRow assignment = selectedDayMissions.stream()
                    .filter(mission -> mission.vehicule.equals(record.vehicule.getMatricule()))
                    .findFirst()
                    .orElse(null);
            calendarVehicleTable.addRow(new Object[] {
                    record.vehicule.getMatricule(),
                    assignment == null ? "Disponible" : "En mission",
                    assignment == null ? "—" : assignment.heure.format(TIME_FORMAT),
                    assignment == null ? "—" : assignment.chauffeur
            });
        }

        calendarChauffeurTable.setRowCount(0);
        for (ParcDatabase.ChauffeurRecord record : chauffeurs) {
            List<String> assignedTimes = new ArrayList<>();
            for (ParcDatabase.MissionRow mission : selectedDayMissions) {
                if (mission.chauffeur.equals(
                        record.chauffeur.getNom() + " " + record.chauffeur.getPrenom())) {
                    assignedTimes.add(mission.heure.format(TIME_FORMAT));
                }
            }
            calendarChauffeurTable.addRow(new Object[] {
                    record.chauffeur.getNom() + " " + record.chauffeur.getPrenom(),
                    assignedTimes.isEmpty() ? "Aucune mission prévue" : String.join(", ", assignedTimes)
            });
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private static String toHex(Color color) {
        return String.format("%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static JPanel formPanel(String[] labels, java.awt.Component[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 12, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER),
                        "Informations",
                        javax.swing.border.TitledBorder.LEADING,
                        javax.swing.border.TitledBorder.TOP,
                        new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13),
                        NAVY),
                BorderFactory.createEmptyBorder(8, 12, 12, 12)));
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setForeground(new Color(61, 74, 95));
            label.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
            panel.add(label);
            fields[i].setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            fields[i].setPreferredSize(new Dimension(200, 34));
            if (fields[i] instanceof JTextField) {
                Border fieldBorder = BorderFactory.createLineBorder(BORDER);
                fields[i].setBackground(Color.WHITE);
                ((JTextField) fields[i]).setBorder(BorderFactory.createCompoundBorder(
                        fieldBorder,
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            }
            panel.add(fields[i]);
        }
        return panel;
    }

    private static JPanel buttonRow(JButton button) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(Color.WHITE);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        panel.add(button);
        return panel;
    }

    private static JPanel listPanel(JPanel form, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        panel.add(form, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(30);
        table.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        table.setForeground(new Color(45, 57, 75));
        table.setGridColor(new Color(235, 239, 245));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(235, 240, 247));
        table.getTableHeader().setForeground(NAVY);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable source, Object value, boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 251, 253));
                }
                return this;
            }
        };
        for (int column = 0; column < table.getColumnModel().getColumnCount(); column++) {
            table.getColumnModel().getColumn(column).setCellRenderer(renderer);
        }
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
        List<ParcDatabase.MissionRow> missions = database.listMissions();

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
        for (ParcDatabase.MissionRow mission : missions) {
            missionTable.addRow(new Object[] {
                    mission.date.format(DATE_FORMAT),
                    mission.heure.format(TIME_FORMAT),
                    mission.chauffeur,
                    mission.vehicule
            });
        }
        chauffeurCount.setText(Integer.toString(chauffeurs.size()));
        vehiculeCount.setText(Integer.toString(vehicules.size()));
        missionCount.setText(Integer.toString(missions.size()));
        displayedMonth = YearMonth.from(selectedDate);
        updateCalendar(chauffeurs, vehicules, missions);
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
