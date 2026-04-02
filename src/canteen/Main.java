package canteen;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import canteen.ui.LoginFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Default Look and Feel will be used.
            }
            new LoginFrame().setVisible(true);
        });
    }
}
