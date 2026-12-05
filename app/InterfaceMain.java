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
                JOptionPane.showMessageDialog(
                        null,
                        "Impossible de se connecter à MySQL.\n"
                                + "Vérifiez que MySQL est démarré et que PARC_DB_USER / PARC_DB_PASSWORD "
                                + "sont configurés.\n\nDétail : " + e.getMessage(),
                        "Connexion à la base de données",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
