package view;

import view.applyforscholarship.ApplyForScholarshipView;
import view.login.LoginView;
import view.viewscholarship.ScholarshipAdsView;
import view.studentactivity.FeedbackView;
import view.studentactivity.NotificationsView;
import controller.ScholarshipSystemController;
import controller.StudentDashboardController;
import controller.AdminManagementController;
import model.ApplicationFeedbackModel;
import model.ScholarshipModel;
import model.StudentNotificationModel;
import model.StudentDashboardModel;
import model.UserModel;
import javax.swing.*; // Used to create GUI components like buttons and labels
import java.awt.*;   // Used for layouts, fonts, and dimensions
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import Theme.Theme;

public class MainFrame extends JFrame implements ScholarshipSystemController.View {

    private static final String LOGIN_CARD = "login";
    private static final String WORKSPACE_CARD = "workspace";
    private static final String DASHBOARD_CARD = "dashboard";
    private static final String ADS_CARD = "ads";
    private static final String APPLICATION_CARD = "application";
    private static final String NOTIFICATIONS_CARD = "notifications";
    private static final String FEEDBACK_CARD = "feedback";
    private static final String ADMIN_APPLICATIONS_CARD = "adminApplications";
    private static final String ADMIN_SCHOLARSHIPS_CARD = "adminScholarships";
    private static final String ADMIN_MERIT_CARD = "adminMerit";

    private final JPanel screenPanel = new JPanel(new CardLayout());
    private final CardLayout screenLayout = (CardLayout) screenPanel.getLayout();
    private final JPanel workspaceContent = new JPanel(new CardLayout());
    private final CardLayout workspaceLayout = (CardLayout) workspaceContent.getLayout();
    private final JPanel navigationPanel = new JPanel();
    private final Map<String, JToggleButton> navigationButtons = new LinkedHashMap<>();
    private final JLabel breadcrumbLabel = new JLabel("Student  /  Dashboard");
    private final JLabel profileInitials = new JLabel("SH", SwingConstants.CENTER);
    private final JLabel profileName = new JLabel(" ");
    private final JLabel profileDetails = new JLabel(" ");

    private ApplyForScholarshipView applicationPanel;
    private ScholarshipAdsView advertisementsPanel;
    private NotificationsView notificationsPanel;
    private FeedbackView feedbackPanel;
    private StudentOverviewView dashboardPanel;
    private AdminOverviewView adminDashboardPanel;
    private AdminApplicationsView adminApplicationsPanel;
    private AdminScholarshipsView adminScholarshipsPanel;
    private AdminMeritCalculationView adminMeritPanel;
    private final ScholarshipSystemController controller;
    private final AdminManagementController adminController = new AdminManagementController();
    private UserModel activeUser;
    private String currentCard = DASHBOARD_CARD;

    public MainFrame() {
        Theme.install();
        setTitle("ScholarsHome");
        setSize(1180, 760);
        setMinimumSize(new Dimension(940, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        controller = new ScholarshipSystemController(this);

        LoginView loginPanel = new LoginView(controller::onLoginSuccess);
        JPanel emptyWorkspace = new JPanel();
        emptyWorkspace.setBackground(Theme.BACKGROUND);
        workspaceContent.add(emptyWorkspace, DASHBOARD_CARD);
        screenPanel.add(loginPanel, LOGIN_CARD);
        screenPanel.add(createWorkspace(), WORKSPACE_CARD);
        add(screenPanel, BorderLayout.CENTER);
        screenLayout.show(screenPanel, LOGIN_CARD);
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.add(createSidebar(), BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.BACKGROUND);
        content.add(createWorkspaceHeader(), BorderLayout.NORTH);
        content.add(workspaceContent, BorderLayout.CENTER);
        workspace.add(content, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.WHITE);
        sidebar.setPreferredSize(new Dimension(246, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 11, 0));
        brand.setBackground(Theme.WHITE);
        brand.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SOFT_BORDER),
                BorderFactory.createEmptyBorder(18, 19, 18, 12)));
        brand.add(Theme.createBrandMark(32));
        JLabel brandName = new JLabel("ScholarsHome");
        brandName.setFont(Theme.DISPLAY.deriveFont(Font.BOLD, 17f));
        brandName.setForeground(Theme.TEXT);
        brand.add(brandName);
        sidebar.add(brand, BorderLayout.NORTH);

        navigationPanel.setLayout(new BoxLayout(navigationPanel, BoxLayout.Y_AXIS));
        navigationPanel.setBackground(Theme.WHITE);
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(16, 11, 12, 11));
        sidebar.add(navigationPanel, BorderLayout.CENTER);

        JPanel accountFooter = new JPanel();
        accountFooter.setLayout(new BoxLayout(accountFooter, BoxLayout.Y_AXIS));
        accountFooter.setBackground(Theme.WHITE);
        accountFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.SOFT_BORDER),
                BorderFactory.createEmptyBorder(13, 13, 14, 13)));

        JPanel account = new JPanel(new BorderLayout(10, 0));
        account.setBackground(Theme.WHITE);
        profileInitials.setOpaque(true);
        profileInitials.setBackground(Theme.SUBTLE);
        profileInitials.setForeground(Theme.PRIMARY);
        profileInitials.setFont(Theme.NORMAL.deriveFont(Font.BOLD));
        profileInitials.setPreferredSize(new Dimension(36, 36));
        profileName.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 12f));
        profileName.setForeground(Theme.TEXT);
        profileDetails.setFont(Theme.SMALL);
        profileDetails.setForeground(Theme.MUTED);
        JPanel accountText = new JPanel();
        accountText.setLayout(new BoxLayout(accountText, BoxLayout.Y_AXIS));
        accountText.setBackground(Theme.WHITE);
        accountText.add(profileName);
        accountText.add(Box.createVerticalStrut(3));
        accountText.add(profileDetails);
        account.add(profileInitials, BorderLayout.WEST);
        account.add(accountText, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Sign out");
        Theme.styleQuietButton(logoutButton);
        logoutButton.setHorizontalAlignment(SwingConstants.LEFT);
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.addActionListener(event -> controller.logout());

        accountFooter.add(account);
        accountFooter.add(Box.createVerticalStrut(10));
        accountFooter.add(logoutButton);
        sidebar.add(accountFooter, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createWorkspaceHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setPreferredSize(new Dimension(0, 58));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));
        breadcrumbLabel.setFont(Theme.NORMAL);
        breadcrumbLabel.setForeground(Theme.TEXT_SECONDARY);
        JLabel systemLabel = new JLabel("SCHOLARSHIP MANAGEMENT");
        systemLabel.setFont(Theme.SMALL.deriveFont(Font.BOLD, 10f));
        systemLabel.setForeground(Theme.MUTED);
        JButton refreshButton = new JButton("Refresh");
        Theme.styleQuietButton(refreshButton);
        refreshButton.addActionListener(event -> refreshCurrentScreen());
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setBackground(Theme.BACKGROUND);
        rightHeader.add(refreshButton);
        rightHeader.add(systemLabel);
        header.add(breadcrumbLabel, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        return header;
    }

    private void updateNavigation(UserModel user) {
        navigationPanel.removeAll();
        navigationButtons.clear();
        ButtonGroup group = new ButtonGroup();
        addNavigationButton(group, "Dashboard", "overview", this::showDashboardPage);
        if ("Student".equals(user.role)) {
            addNavigationButton(group, "Scholarships", "scholarships",
                    () -> controller.browseScholarships());
            addNavigationButton(group, "My Applications", "feedback",
                    () -> controller.viewFeedback());
            addNavigationButton(group, "Notifications", "notifications",
                    () -> controller.viewNotifications());
        } else {
            addNavigationButton(group, "Applications", "adminApplications",
                    this::showAdminApplications);
            addNavigationButton(group, "Scholarships", "adminScholarships",
                    this::showAdminScholarships);
            addNavigationButton(group, "Merit Calculation", "adminMerit",
                    () -> showAdminMeritCalculation(null));
        }
        navigationPanel.revalidate();
        navigationPanel.repaint();
        setActiveNavigation("overview");
    }

    private void addNavigationButton(ButtonGroup group, String label, String key, Runnable action) {
        JToggleButton button = new JToggleButton(label);
        Theme.styleNavigationButton(button, false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.addItemListener(event ->
                Theme.styleNavigationButton(button, button.isSelected()));
        button.addActionListener(event -> action.run());
        group.add(button);
        navigationPanel.add(button);
        navigationPanel.add(Box.createVerticalStrut(4));
        navigationButtons.put(key, button);
    }

    private void setActiveNavigation(String key) {
        JToggleButton button = navigationButtons.get(key);
        if (button != null) button.setSelected(true);
    }

    private void showDashboardPage() {
        currentCard = DASHBOARD_CARD;
        workspaceLayout.show(workspaceContent, DASHBOARD_CARD);
        updateBreadcrumb("Dashboard");
        setActiveNavigation("overview");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    private void updateBreadcrumb(String page) {
        String role = activeUser == null ? "Workspace" : activeUser.role;
        breadcrumbLabel.setText(role + "  /  " + page);
    }

    @Override
    public void showDashboard(UserModel user) {
        clearTransientScreens();
        activeUser = user;
        boolean student = "Student".equals(user.role);
        if (student) {
            StudentDashboardModel data = new StudentDashboardController().load(user);
            dashboardPanel = new StudentOverviewView(user, data,
                    controller::browseScholarships,
                    controller::resumeDraft,
                    controller::viewFeedback,
                    controller::viewNotifications);
            workspaceContent.add(dashboardPanel, DASHBOARD_CARD);
        } else {
            adminDashboardPanel = new AdminOverviewView(user, adminController,
                    this::showAdminApplications, this::showAdminScholarships);
            workspaceContent.add(adminDashboardPanel, DASHBOARD_CARD);
        }
        profileInitials.setText(getInitials(user.name));
        profileName.setText(user.name);
        profileDetails.setText(user.role + "  ·  " + user.registrationNumber);
        updateNavigation(user);
        showDashboardPage();
    }

    @Override
    public void showScholarshipBrowser(Runnable onBack, Consumer<ScholarshipModel> onApply) {
        if (advertisementsPanel == null) {
            advertisementsPanel = new ScholarshipAdsView(onBack, onApply);
            workspaceContent.add(advertisementsPanel, ADS_CARD);
        } else {
            advertisementsPanel.refresh();
        }

        currentCard = ADS_CARD;
        workspaceLayout.show(workspaceContent, ADS_CARD);
        updateBreadcrumb("Scholarships");
        setActiveNavigation("scholarships");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    @Override
    public void showApplication(UserModel user, ScholarshipModel scholarship, Runnable onBack) {
        if (applicationPanel != null) workspaceContent.remove(applicationPanel);

        if (scholarship == null) {
            applicationPanel = new ApplyForScholarshipView(
                user.name, user.registrationNumber, onBack);
        } else {
            applicationPanel = new ApplyForScholarshipView(
                user.name,
                user.registrationNumber,
                scholarship.category,
                scholarship.title,
                onBack
            );
        }

        workspaceContent.add(applicationPanel, APPLICATION_CARD);
        workspaceContent.revalidate();
        workspaceContent.repaint();
        currentCard = APPLICATION_CARD;
        workspaceLayout.show(workspaceContent, APPLICATION_CARD);
        updateBreadcrumb("Scholarship Application");
        setActiveNavigation("scholarships");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    @Override
    public void showNotifications(List<StudentNotificationModel> notifications, Runnable onBack) {
        if (notificationsPanel != null) workspaceContent.remove(notificationsPanel);
        notificationsPanel = new NotificationsView(notifications, onBack);
        workspaceContent.add(notificationsPanel, NOTIFICATIONS_CARD);
        workspaceContent.revalidate();
        workspaceContent.repaint();
        currentCard = NOTIFICATIONS_CARD;
        workspaceLayout.show(workspaceContent, NOTIFICATIONS_CARD);
        updateBreadcrumb("Notifications");
        setActiveNavigation("notifications");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    @Override
    public void showFeedback(List<ApplicationFeedbackModel> applications, Runnable onBack) {
        if (feedbackPanel != null) workspaceContent.remove(feedbackPanel);
        feedbackPanel = new FeedbackView(applications, onBack);
        workspaceContent.add(feedbackPanel, FEEDBACK_CARD);
        workspaceContent.revalidate();
        workspaceContent.repaint();
        currentCard = FEEDBACK_CARD;
        workspaceLayout.show(workspaceContent, FEEDBACK_CARD);
        updateBreadcrumb("My Applications");
        setActiveNavigation("feedback");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    private void showAdminApplications() {
        if (activeUser == null || !"Admin".equals(activeUser.role)) return;
        if (adminApplicationsPanel != null) workspaceContent.remove(adminApplicationsPanel);
        adminApplicationsPanel = new AdminApplicationsView(adminController, this::showAdminMeritCalculation);
        workspaceContent.add(adminApplicationsPanel, ADMIN_APPLICATIONS_CARD);
        workspaceContent.revalidate();
        workspaceContent.repaint();
        currentCard = ADMIN_APPLICATIONS_CARD;
        workspaceLayout.show(workspaceContent, ADMIN_APPLICATIONS_CARD);
        updateBreadcrumb("Applications Review");
        setActiveNavigation("adminApplications");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    private void showAdminScholarships() {
        if (activeUser == null || !"Admin".equals(activeUser.role)) return;
        if (adminScholarshipsPanel != null) workspaceContent.remove(adminScholarshipsPanel);
        adminScholarshipsPanel = new AdminScholarshipsView(adminController);
        workspaceContent.add(adminScholarshipsPanel, ADMIN_SCHOLARSHIPS_CARD);
        workspaceContent.revalidate();
        workspaceContent.repaint();
        currentCard = ADMIN_SCHOLARSHIPS_CARD;
        workspaceLayout.show(workspaceContent, ADMIN_SCHOLARSHIPS_CARD);
        updateBreadcrumb("Manage Scholarships");
        setActiveNavigation("adminScholarships");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    private void showAdminMeritCalculation(String initialScholarshipTitle) {
        if (activeUser == null || !"Admin".equals(activeUser.role)) return;
        if (adminMeritPanel != null) workspaceContent.remove(adminMeritPanel);
        adminMeritPanel = new AdminMeritCalculationView(adminController, initialScholarshipTitle);
        workspaceContent.add(adminMeritPanel, ADMIN_MERIT_CARD);
        workspaceContent.revalidate();
        workspaceContent.repaint();
        currentCard = ADMIN_MERIT_CARD;
        workspaceLayout.show(workspaceContent, ADMIN_MERIT_CARD);
        updateBreadcrumb("Merit Calculation");
        setActiveNavigation("adminMerit");
        screenLayout.show(screenPanel, WORKSPACE_CARD);
    }

    private void refreshCurrentScreen() {
        if (activeUser == null) return;
        switch (currentCard) {
            case DASHBOARD_CARD:
                showDashboard(activeUser);
                break;
            case ADS_CARD:
                controller.browseScholarships();
                break;
            case NOTIFICATIONS_CARD:
                controller.viewNotifications();
                break;
            case FEEDBACK_CARD:
                controller.viewFeedback();
                break;
            case ADMIN_APPLICATIONS_CARD:
                showAdminApplications();
                break;
            case ADMIN_SCHOLARSHIPS_CARD:
                showAdminScholarships();
                break;
            case ADMIN_MERIT_CARD:
                showAdminMeritCalculation(null);
                break;
            case APPLICATION_CARD:
                if (applicationPanel != null) {
                    applicationPanel.revalidate();
                    applicationPanel.repaint();
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void clearTransientScreens() {
        if (dashboardPanel != null) {
            workspaceContent.remove(dashboardPanel);
            dashboardPanel = null;
        }
        if (adminDashboardPanel != null) {
            workspaceContent.remove(adminDashboardPanel);
            adminDashboardPanel = null;
        }
        if (applicationPanel != null) {
            workspaceContent.remove(applicationPanel);
            applicationPanel = null;
        }
        if (notificationsPanel != null) {
            workspaceContent.remove(notificationsPanel);
            notificationsPanel = null;
        }
        if (feedbackPanel != null) {
            workspaceContent.remove(feedbackPanel);
            feedbackPanel = null;
        }
        if (adminApplicationsPanel != null) {
            workspaceContent.remove(adminApplicationsPanel);
            adminApplicationsPanel = null;
        }
        if (adminScholarshipsPanel != null) {
            workspaceContent.remove(adminScholarshipsPanel);
            adminScholarshipsPanel = null;
        }
        if (adminMeritPanel != null) {
            workspaceContent.remove(adminMeritPanel);
            adminMeritPanel = null;
        }
        workspaceContent.revalidate();
        workspaceContent.repaint();
    }

    @Override
    public void showLogin() {
        activeUser = null;
        screenLayout.show(screenPanel, LOGIN_CARD);
    }

    private static String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "SH";
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
