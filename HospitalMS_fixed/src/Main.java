import database.FileDatabase;
import gui.LoginWindow;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        FileDatabase.initialize();
        SwingUtilities.invokeLater(() -> new LoginWindow().setVisible(true));
    }
}
