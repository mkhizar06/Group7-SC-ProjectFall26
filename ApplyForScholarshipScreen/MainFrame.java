package ApplyForScholarshipScreen;

import javax.swing.*; // Used to create GUI components like buttons and labels
import java.awt.*;   // Used for layouts, fonts, and dimensions
import Theme.Theme;

// MainFrame is the main window of our application (template modified for Scholarship System)
public class MainFrame extends JFrame {

    private static final String WELCOME_CARD = "welcome";
    private static final String APPLICATION_CARD = "application";

    // Constructor: runs automatically when a MainFrame object is created
    public MainFrame() {
        // Set shared Swing defaults before constructing the welcome and application screens.
        Theme.install();

        setTitle("Scholarship Management System"); // Sets the window title
        setSize(1000, 700); // Sets the window width and height
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Closes the program when the window closes
        setLocationRelativeTo(null); // Places the window in the center of the screen
        setLayout(new BorderLayout()); // Divides the window into five regions

        JPanel screenPanel = new JPanel(new CardLayout());
        CardLayout screenLayout = (CardLayout) screenPanel.getLayout();

        // Top panel for displaying the welcome message
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(0, 350));

        JLabel titleLabel = new JLabel(
            "Welcome to the Scholarship Management System",
            SwingConstants.CENTER
        );
        Theme.styleHeading(titleLabel);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.add(topPanel, BorderLayout.NORTH);

        // Panel to hold the buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        // Button that opens our new screen
        JButton applyButton = new JButton("Apply for Scholarship");
        applyButton.setPreferredSize(new Dimension(200, 30));
        // Use the shared primary-action style for the main navigation button.
        Theme.styleButton(applyButton);
        buttonPanel.add(applyButton);
        welcomePanel.add(buttonPanel, BorderLayout.CENTER);

        ApplyForScholarship applicationPanel = new ApplyForScholarship(
            null,
            null,
            () -> screenLayout.show(screenPanel, WELCOME_CARD)
        );
        screenPanel.add(welcomePanel, WELCOME_CARD);
        screenPanel.add(applicationPanel, APPLICATION_CARD);
        add(screenPanel, BorderLayout.CENTER);

        applyButton.addActionListener(e -> screenLayout.show(screenPanel, APPLICATION_CARD));

        setVisible(true); // Makes the window visible on the screen
    }
}
