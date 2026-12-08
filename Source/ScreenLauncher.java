package Source;

import javax.swing.*;

// Opens any screen (JPanel) in its own window
public class ScreenLauncher {
    public static void show(String title, JPanel screen) {
        // Swing windows should be created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.add(screen);
            frame.setVisible(true);
        });
    }
}