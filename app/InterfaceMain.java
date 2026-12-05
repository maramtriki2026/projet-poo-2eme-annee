package app;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class InterfaceMain {

    private InterfaceMain() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ParcDatabase database = new ParcDatabase();
            try {
                database.initialize();
                new ParcFrame(database).setVisible(true);
            } catch (java.sql.SQLException e) {
                boolean driverMissing = e.getMessage() != null
                        && e.getMessage().startsWith("No suitable driver found");
                String guidance = driverMissing
                        ? "Le pilote PostgreSQL n'a pas été chargé. Lancez l'application avec Maven : "
                                + "mvn compile exec:java '-Dexec.mainClass=app.InterfaceMain'."
                        : "Vérifiez que PostgreSQL est démarré et que PARC_DB_USER / PARC_DB_PASSWORD "
                                + "sont configurés.";
                JOptionPane.showMessageDialog(
                        null,
                        "Impossible de se connecter à PostgreSQL.\n" + guidance + "\n\nDétail : " + e.getMessage(),
                        "Connexion à la base de données",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
