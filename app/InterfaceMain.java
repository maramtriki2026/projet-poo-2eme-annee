package app;

import java.util.Arrays;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class InterfaceMain {

    private InterfaceMain() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String user = environmentValue("PARC_DB_USER", "postgres");
            String password = System.getenv("PARC_DB_PASSWORD");
            if (password == null || password.isEmpty()) {
                JPasswordField passwordField = new JPasswordField(20);
                int result = JOptionPane.showConfirmDialog(
                        null,
                        passwordField,
                        "Mot de passe PostgreSQL",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);
                if (result != JOptionPane.OK_OPTION) {
                    return;
                }
                char[] enteredPassword = passwordField.getPassword();
                password = new String(enteredPassword);
                Arrays.fill(enteredPassword, '\0');
            }

            ParcDatabase database = new ParcDatabase(user, password);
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

    private static String environmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }
}
