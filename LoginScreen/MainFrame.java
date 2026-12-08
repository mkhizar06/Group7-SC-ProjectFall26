package LoginScreen;

import ApplyForScholarshipScreen.ApplyForScholarship;
import ViewScholarshipAds.ViewScholarshipAds;
import controller.ScholarshipSystemController;
import model.Scholarship;
import model.User;
import javax.swing.*; // Used to create GUI components like buttons and labels
import java.awt.*;   // Used for layouts, fonts, and dimensions
import java.util.function.Consumer;
import Theme.Theme;

// MainFrame is the main window of our application (now starts with the Login screen)
public class MainFrame extends JFrame implements ScholarshipSystemController.View {

    private static final String LOGIN_CARD = "login";
    private static final String WELCOME_CARD = "welcome";
    private static final String ADS_CARD = "ads";
    private static final String APPLICATION_CARD = "application";

    private final JPanel screenPanel = new JPanel(new CardLayout());
    private final CardLayout screenLayout = (CardLayout) screenPanel.getLayout();

    // Parts of the welcome screen that change per logged-in user
    private final JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel roleLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JButton viewScholarshipsButton = new JButton("Browse Scholarships");
    private final JButton applyButton = new JButton("Apply for Scholarship");

    private ApplyForScholarship applicationPanel;
    private ViewScholarshipAds advertisementsPanel;
    private final ScholarshipSystemController controller;

    // Constructor: runs automatically when a MainFrame object is created
    public MainFrame() {
        // Set shared Swing defaults before any screen cards are constructed.
        Theme.install();

        setTitle("Scholarship Management System"); // Sets the window title
        setSize(1000, 700); // Sets the window width and height
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Closes the program when the window closes
        setLocationRelativeTo(null); // Places the window in the center of the screen
        setLayout(new BorderLayout()); // Divides the window into five regions
        controller = new ScholarshipSystemController(this);

        // ---------- Login screen ----------
        Login loginPanel = new Login(controller::onLoginSuccess);

        // ---------- Welcome screen ----------
        // Top panel for displaying the welcome message
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(0, 350));
        Theme.styleHeading(titleLabel);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        roleLabel.setFont(Theme.NORMAL);
        roleLabel.setForeground(Theme.SECONDARY);
        topPanel.add(roleLabel, BorderLayout.SOUTH);

        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.add(topPanel, BorderLayout.NORTH);

        // Panel to hold the buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        viewScholarshipsButton.setPreferredSize(new Dimension(220, 40));
        applyButton.setPreferredSize(new Dimension(200, 30));
        JButton logoutButton = new JButton("Logout");
        logoutButton.setPreferredSize(new Dimension(200, 30));
        // Make scholarship browsing the primary next step after login.
        Theme.styleButton(viewScholarshipsButton);
        Theme.styleQuietButton(applyButton);
        Theme.styleQuietButton(logoutButton);
        buttonPanel.add(viewScholarshipsButton);
        buttonPanel.add(applyButton);
        buttonPanel.add(logoutButton);
        welcomePanel.add(buttonPanel, BorderLayout.CENTER);

        // ---------- Register the screens ----------
        screenPanel.add(loginPanel, LOGIN_CARD);
        screenPanel.add(welcomePanel, WELCOME_CARD);
        add(screenPanel, BorderLayout.CENTER);

        // ---------- Button actions ----------
        viewScholarshipsButton.addActionListener(e -> controller.browseScholarships());
        applyButton.addActionListener(e -> controller.startApplication(null));
        logoutButton.addActionListener(e -> controller.logout());

        screenLayout.show(screenPanel, LOGIN_CARD); // app opens on the Login screen
        setVisible(true); // Makes the window visible on the screen
    }

    @Override
    public void showDashboard(User user) {
        clearTransientScreens();
        titleLabel.setText("Welcome, " + user.name);
        roleLabel.setText("Logged in as " + user.role + " (" + user.email + ")");

        if (user.role.equals("Student")) {
            viewScholarshipsButton.setVisible(true);
            applyButton.setVisible(true);
        } else {
            // Admin screens (post ads, review applications) will be added in later sprints
            viewScholarshipsButton.setVisible(false);
            applyButton.setVisible(false);
        }

        screenLayout.show(screenPanel, WELCOME_CARD);
    }

    @Override
    public void showScholarshipBrowser(Runnable onBack, Consumer<Scholarship> onApply) {
        if (advertisementsPanel == null) {
            advertisementsPanel = new ViewScholarshipAds(onBack, onApply);
            screenPanel.add(advertisementsPanel, ADS_CARD);
        } else {
            advertisementsPanel.refresh();
        }

        screenLayout.show(screenPanel, ADS_CARD);
    }

    @Override
    public void showApplication(User user, Scholarship scholarship, Runnable onBack) {
        if (applicationPanel != null) screenPanel.remove(applicationPanel);

        if (scholarship == null) {
            applicationPanel = new ApplyForScholarship(
                user.name, user.registrationNumber, onBack);
        } else {
            applicationPanel = new ApplyForScholarship(
                user.name,
                user.registrationNumber,
                scholarship.category,
                scholarship.title,
                onBack
            );
        }

        screenPanel.add(applicationPanel, APPLICATION_CARD);
        screenPanel.revalidate();
        screenPanel.repaint();
        screenLayout.show(screenPanel, APPLICATION_CARD);
    }

    @Override
    public void clearTransientScreens() {
        if (applicationPanel != null) {
            screenPanel.remove(applicationPanel);
            applicationPanel = null;
        }
    }

    @Override
    public void showLogin() {
        titleLabel.setText("");
        roleLabel.setText(" ");
        viewScholarshipsButton.setVisible(false);
        applyButton.setVisible(false);
        screenLayout.show(screenPanel, LOGIN_CARD);
    }
}
