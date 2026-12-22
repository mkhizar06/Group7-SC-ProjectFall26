
package view.login;

import javax.swing.*; // Provides GUI components like buttons, labels, and text fields
import java.awt.*;   // Provides layouts, spacing, and positioning tools
import java.util.function.Consumer;
import controller.LoginController;
import controller.SignupController;
import model.UserModel;
import repository.UserRepository;
import Theme.Theme; // Provides colors, fonts, and styling methods for consistent look and feel



// Login class creates the "Login" screen
// (same layout style as ApplyForScholarship: BorderLayout + GridBagLayout form)
public class LoginView extends JPanel {
    private static final String LOGIN_MODE = "login";
    private static final String SIGNUP_MODE = "signup";

    public LoginView() {
        this(user -> {});
    }

    // onSuccess is called with the User object when the credentials are correct
    public LoginView(Consumer<UserModel> onSuccess) {
        this(onSuccess, new LoginController(new UserRepository()));
    }

    public LoginView(Consumer<UserModel> onSuccess, LoginController controller) {
        this(onSuccess, controller, new SignupController(new UserRepository()));
    }

    public LoginView(Consumer<UserModel> onSuccess, LoginController controller,
            SignupController signupController) {
        boolean initialAdminSetupAvailable = false;
        String adminSetupCheckError = null;
        try {
            initialAdminSetupAvailable = signupController.isInitialAdminSetupAvailable();
        } catch (IllegalStateException exception) {
            adminSetupCheckError = exception.getMessage();
        }
        Theme.install();
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        JLabel modeLabel = new JLabel("Login");
        modeLabel.setFont(Theme.NORMAL.deriveFont(Font.BOLD));
        modeLabel.setForeground(Theme.MUTED);

        JLabel loginTitle = new JLabel("Sign in to your account");
        JLabel signupTitle = new JLabel("Create student account");
        JLabel loginDescription = new JLabel(
                "Select your role and enter your university credentials.");
        JLabel signupDescription = new JLabel(
                "Register with your university email and registration number.");
        styleAuthTitle(loginTitle);
        styleAuthTitle(signupTitle);
        Theme.styleMutedLabel(loginDescription);
        Theme.styleMutedLabel(signupDescription);

        JPanel loginCard = createAuthCard(loginTitle, loginDescription);
        JPanel signupCard = createAuthCard(signupTitle, signupDescription);
        signupCard.setPreferredSize(new Dimension(440, 620));

        JToggleButton studentButton = new RoleSegmentButton("Student");
        JToggleButton adminButton = new RoleSegmentButton("Admin");
        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(studentButton);
        roleGroup.add(adminButton);
        studentButton.setSelected(initialAdminSetupAvailable);
        adminButton.setSelected(!initialAdminSetupAvailable);
        JPanel roleOptions = new RoleOptionsPanel();
        roleOptions.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        roleOptions.add(studentButton);
        roleOptions.add(adminButton);
        studentButton.setForeground(Theme.PRIMARY);
        adminButton.setForeground(Theme.MUTED);
        studentButton.addItemListener(event ->
            studentButton.setForeground(studentButton.isSelected()
                ? Theme.PRIMARY : Theme.MUTED));
        adminButton.addItemListener(event ->
            adminButton.setForeground(adminButton.isSelected()
                ? Theme.PRIMARY : Theme.MUTED));
        addStackedField(loginCard, "Login as", roleOptions);

        JTextField emailField = createTextField("name@student.qau.edu.pk");
        JPasswordField passwordField = createPasswordField("Enter your password");
        addStackedField(loginCard, "University email", emailField);
        addStackedField(loginCard, "Password", passwordField);

        JCheckBox showPassword = createCheckBox("Show password");
        char loginEcho = passwordField.getEchoChar();
        showPassword.addActionListener(event -> passwordField.setEchoChar(
                showPassword.isSelected() ? (char) 0 : loginEcho));
        loginCard.add(showPassword);
        loginCard.add(Box.createVerticalStrut(12));

        JLabel loginMessage = createMessageLabel();
        loginCard.add(loginMessage);
        loginCard.add(Box.createVerticalStrut(12));

        JButton loginButton = new JButton("Login");
        JButton clearButton = new JButton("Clear");
        Theme.styleButton(loginButton);
        Theme.styleQuietButton(clearButton);
        loginButton.setPreferredSize(new Dimension(260, 41));
        clearButton.setPreferredSize(new Dimension(69, 41));
        JPanel loginActions = new JPanel(new BorderLayout(10, 0));
        loginActions.setBackground(Theme.WHITE);
        loginActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginActions.setPreferredSize(new Dimension(360, 41));
        loginActions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 41));
        loginActions.add(loginButton, BorderLayout.CENTER);
        loginActions.add(clearButton, BorderLayout.EAST);
        loginCard.add(loginActions);

        JButton showSignupButton = createLinkButton("New student? Create account");
        JPanel signupLink = centered(showSignupButton);
        signupLink.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        loginCard.add(signupLink);
        JButton firstAdminSetupButton = createLinkButton("Set up the first administrator");
        JPanel adminSetupLink = centered(firstAdminSetupButton);
        adminSetupLink.setVisible(initialAdminSetupAvailable);
        loginCard.add(adminSetupLink);

        JTextField nameField = createTextField("e.g. Zainab Farooq");
        JTextField signupEmailField = createTextField("name@student.qau.edu.pk");
        JTextField registrationField = createTextField("Registration or staff ID");
        JPasswordField signupPasswordField = createPasswordField("Min. 8 characters");
        JPasswordField confirmationField = createPasswordField("Repeat password");
        signupPasswordField.setPreferredSize(new Dimension(160, 40));
        confirmationField.setPreferredSize(new Dimension(160, 40));
        addStackedField(signupCard, "Full name", nameField);
        addStackedField(signupCard, "University email", signupEmailField);
        addStackedField(signupCard, "Registration number / staff ID", registrationField);

        JPanel passwordPair = new JPanel(new GridLayout(1, 2, 12, 0));
        passwordPair.setBackground(Theme.WHITE);
        JPanel passwordColumn = createFieldColumn("Password", signupPasswordField);
        JPanel confirmationColumn = createFieldColumn("Confirm password", confirmationField);
        passwordPair.add(passwordColumn);
        passwordPair.add(confirmationColumn);
        passwordPair.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupCard.add(passwordPair);
        signupCard.add(Box.createVerticalStrut(12));

        JCheckBox showSignupPasswords = createCheckBox("Show passwords");
        char signupEcho = signupPasswordField.getEchoChar();
        showSignupPasswords.addActionListener(event -> {
            char echo = showSignupPasswords.isSelected() ? (char) 0 : signupEcho;
            signupPasswordField.setEchoChar(echo);
            confirmationField.setEchoChar(echo);
        });
        signupCard.add(showSignupPasswords);
        signupCard.add(Box.createVerticalStrut(12));

        JLabel signupMessage = createMessageLabel();
        signupCard.add(signupMessage);
        signupCard.add(Box.createVerticalStrut(12));

        JButton registerButton = new JButton("Create account");
        JButton backToLoginButton = createLinkButton("Already registered? Sign in");
        Theme.styleButton(registerButton);
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signupCard.add(registerButton);
        JPanel backLink = centered(backToLoginButton);
        backLink.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        signupCard.add(backLink);

        boolean[] adminSetupMode = {false};
        CardLayout cardLayout = new CardLayout();
        JPanel cards = new JPanel(cardLayout);
        cards.setBackground(Theme.BACKGROUND);
        cards.add(loginCard, LOGIN_MODE);
        cards.add(signupCard, SIGNUP_MODE);

        JPanel cardHolder = new JPanel(new GridBagLayout());
        cardHolder.setBackground(Theme.BACKGROUND);
        cardHolder.add(cards);
        JScrollPane cardScroll = new JScrollPane(cardHolder,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cardScroll.setBorder(BorderFactory.createEmptyBorder());
        cardScroll.setOpaque(false);
        cardScroll.getViewport().setOpaque(false);
        cardScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel authTop = new JPanel(new BorderLayout());
        authTop.setBackground(Theme.BACKGROUND);
        authTop.setBorder(BorderFactory.createEmptyBorder(22, 32, 0, 32));
        authTop.add(modeLabel, BorderLayout.EAST);

        JPanel authPanel = new JPanel(new BorderLayout());
        authPanel.setBackground(Theme.BACKGROUND);
        authPanel.add(authTop, BorderLayout.NORTH);
        authPanel.add(cardScroll, BorderLayout.CENTER);

        JPanel screen = new JPanel(new GridBagLayout());
        screen.setBackground(Theme.BACKGROUND);
        GridBagConstraints leftConstraints = new GridBagConstraints();
        leftConstraints.gridx = 0;
        leftConstraints.gridy = 0;
        leftConstraints.weightx = 5;
        leftConstraints.weighty = 1;
        leftConstraints.fill = GridBagConstraints.BOTH;
        screen.add(createInstitutionalPanel(), leftConstraints);
        GridBagConstraints rightConstraints = new GridBagConstraints();
        rightConstraints.gridx = 1;
        rightConstraints.gridy = 0;
        rightConstraints.weightx = 7;
        rightConstraints.weighty = 1;
        rightConstraints.fill = GridBagConstraints.BOTH;
        screen.add(authPanel, rightConstraints);
        add(screen, BorderLayout.CENTER);

        Runnable showLoginMode = () -> {
            adminSetupMode[0] = false;
            modeLabel.setText("Login");
            cardLayout.show(cards, LOGIN_MODE);
            setMessage(signupMessage, "", false);
        };
        Runnable showSignupMode = () -> {
            adminSetupMode[0] = false;
            modeLabel.setText("Create account");
            signupTitle.setText("Create student account");
            signupDescription.setText("Register with your university email and registration number.");
            registerButton.setText("Create account");
            cardLayout.show(cards, SIGNUP_MODE);
            setMessage(loginMessage, "", false);
            setMessage(signupMessage, "", false);
        };
        Runnable showAdminSetupMode = () -> {
            adminSetupMode[0] = true;
            modeLabel.setText("Administrator setup");
            signupTitle.setText("Set up administrator account");
            signupDescription.setText("Create the one-time administrator account for this system.");
            registerButton.setText("Create administrator");
            cardLayout.show(cards, SIGNUP_MODE);
            setMessage(loginMessage, "", false);
            setMessage(signupMessage, "", false);
        };
        showSignupButton.addActionListener(event -> showSignupMode.run());
        firstAdminSetupButton.addActionListener(event -> showAdminSetupMode.run());
        backToLoginButton.addActionListener(event -> showLoginMode.run());

        if (adminSetupCheckError != null) {
            setMessage(loginMessage, adminSetupCheckError, false);
        }

        clearButton.addActionListener(event -> {
            emailField.setText("");
            passwordField.setText("");
            setMessage(loginMessage, "", false);
            emailField.requestFocusInWindow();
        });

        registerButton.addActionListener(event -> {
            char[] passwordChars = signupPasswordField.getPassword();
            char[] confirmationChars = confirmationField.getPassword();
            String password = new String(passwordChars);
            String confirmation = new String(confirmationChars);
            java.util.Arrays.fill(passwordChars, '\0');
            java.util.Arrays.fill(confirmationChars, '\0');

                SignupController.SignupResult result = adminSetupMode[0]
                    ? signupController.setupInitialAdmin(nameField.getText(), signupEmailField.getText(),
                        registrationField.getText(), password, confirmation)
                    : signupController.signup(nameField.getText(), signupEmailField.getText(),
                        registrationField.getText(), password, confirmation);
            setMessage(signupMessage, result.message, result.succeeded);
            if (result.succeeded) {
                String normalizedEmail = LoginController.normalizeEmail(signupEmailField.getText());
                boolean createdAdmin = adminSetupMode[0];
                nameField.setText("");
                signupEmailField.setText("");
                registrationField.setText("");
                signupPasswordField.setText("");
                confirmationField.setText("");
                showLoginMode.run();
                if (createdAdmin) {
                    adminSetupLink.setVisible(false);
                    adminButton.setSelected(true);
                    loginCard.revalidate();
                    loginCard.repaint();
                }
                emailField.setText(normalizedEmail);
                setMessage(loginMessage, result.message, true);
            }
        });

        Runnable doLogin = () -> {
            char[] passwordChars = passwordField.getPassword();
            String password = new String(passwordChars);
            java.util.Arrays.fill(passwordChars, '\0');
            String selectedRole = studentButton.isSelected() ? "Student" : "Admin";
            LoginController.LoginResult result = controller.login(
                    emailField.getText(), password, selectedRole);
            setMessage(loginMessage, result.message, result.succeeded());
            if (!result.succeeded()) {
                passwordField.setText("");
                loginButton.setEnabled(!result.locked);
                return;
            }

            emailField.setText("");
            passwordField.setText("");
            onSuccess.accept(result.user);
        };

        loginButton.addActionListener(event -> doLogin.run());
        passwordField.addActionListener(event -> doLogin.run());
        emailField.addActionListener(event -> passwordField.requestFocusInWindow());
        nameField.addActionListener(event -> signupEmailField.requestFocusInWindow());
        signupEmailField.addActionListener(event -> registrationField.requestFocusInWindow());
        registrationField.addActionListener(event -> signupPasswordField.requestFocusInWindow());
        signupPasswordField.addActionListener(event -> confirmationField.requestFocusInWindow());
        confirmationField.addActionListener(event -> registerButton.doClick());
    }

    private static JPanel createAuthCard(JLabel title, JLabel description) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        Theme.styleCard(card);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(24, 26, 22, 26)));
        card.setPreferredSize(new Dimension(440, 520));
        card.add(title);
        card.add(Box.createVerticalStrut(5));
        card.add(description);
        card.add(Box.createVerticalStrut(22));
        return card;
    }

    private static void styleAuthTitle(JLabel title) {
        title.setFont(Theme.DISPLAY.deriveFont(Font.BOLD, 23f));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static JTextField createTextField(String placeholder) {
        JTextField field = new PromptTextField(placeholder);
        Theme.styleInput(field);
        field.setPreferredSize(new Dimension(360, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private static JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new PromptPasswordField(placeholder);
        Theme.styleInput(field);
        field.setPreferredSize(new Dimension(360, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private static JPanel createFieldColumn(String labelText, JComponent field) {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(Theme.WHITE);
        JLabel label = createFieldLabel(labelText);
        column.add(label);
        column.add(Box.createVerticalStrut(3));
        column.add(field);
        return column;
    }

    private static void addStackedField(JPanel panel, String labelText, JComponent field) {
        panel.add(createFieldColumn(labelText, field));
        panel.add(Box.createVerticalStrut(8));
    }

    private static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 12f));
        label.setForeground(Theme.TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static JCheckBox createCheckBox(String text) {
        JCheckBox checkBox = new JCheckBox(text);
        checkBox.setFont(Theme.SMALL.deriveFont(13f));
        checkBox.setForeground(Theme.TEXT_SECONDARY);
        checkBox.setBackground(Theme.WHITE);
        checkBox.setOpaque(true);
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        return checkBox;
    }

    private static JButton createLinkButton(String text) {
        JButton button = new JButton(text);
        button.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 12f));
        button.setForeground(Theme.SECONDARY);
        button.setBackground(Theme.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JPanel centered(JComponent component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panel.setBackground(Theme.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(component);
        return panel;
    }

    private static JLabel createMessageLabel() {
        JLabel message = new JLabel(" ");
        message.setFont(Theme.SMALL);
        message.setAlignmentX(Component.LEFT_ALIGNMENT);
        message.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return message;
    }

    private static void setMessage(JLabel label, String text, boolean success) {
        label.setText(text == null || text.isEmpty() ? " " : "  " + text);
        label.setOpaque(text != null && !text.isEmpty());
        if (text == null || text.isEmpty()) {
            label.setBorder(BorderFactory.createEmptyBorder());
            label.setBackground(Theme.WHITE);
            label.setForeground(Theme.TEXT);
        } else {
            label.setBackground(success ? Theme.SUCCESS_BACKGROUND : Theme.ERROR_BACKGROUND);
            label.setForeground(success ? Theme.SUCCESS : Theme.ERROR);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(success
                            ? new Color(197, 226, 207) : new Color(236, 200, 200)),
                    BorderFactory.createEmptyBorder(7, 7, 7, 7)));
        }
    }

    private static class PromptTextField extends JTextField {
        private final String placeholder;

        private PromptTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (!getText().isEmpty() || hasFocus()) return;
            paintPlaceholder(graphics, placeholder);
        }

        protected void paintPlaceholder(Graphics graphics, String text) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setFont(getFont());
            g.setColor(Theme.FAINT);
            FontMetrics metrics = g.getFontMetrics();
            Insets insets = getInsets();
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g.drawString(text, insets.left + 2, y);
            g.dispose();
        }
    }

    private static final class PromptPasswordField extends JPasswordField {
        private final String placeholder;

        private PromptPasswordField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getPassword().length > 0 || hasFocus()) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setFont(getFont());
            g.setColor(Theme.FAINT);
            FontMetrics metrics = g.getFontMetrics();
            Insets insets = getInsets();
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g.drawString(placeholder, insets.left + 2, y);
            g.dispose();
        }
    }

    private static final class RoleOptionsPanel extends JPanel {
        private RoleOptionsPanel() {
            super(new GridLayout(1, 2, 4, 0));
            setOpaque(false);
            setPreferredSize(new Dimension(240, 36));
            setMaximumSize(new Dimension(260, 36));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.SUBTLE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g.setColor(Theme.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class RoleSegmentButton extends JToggleButton {
        private RoleSegmentButton(String label) {
            super(label);
            setFont(Theme.NORMAL.deriveFont(Font.BOLD, 12f));
            setForeground(Theme.MUTED);
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g.setColor(Theme.SELECTED);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g.setColor(Theme.PRIMARY);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static JPanel createInstitutionalPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Theme.DEEP);
        panel.setPreferredSize(new Dimension(490, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 38, 30, 38));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandRow.setBackground(Theme.DEEP);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.add(Theme.createBrandMark(38));
        JPanel brandLabels = new JPanel();
        brandLabels.setLayout(new BoxLayout(brandLabels, BoxLayout.Y_AXIS));
        brandLabels.setBackground(Theme.DEEP);
        JLabel brand = new JLabel("ScholarsHome");
        brand.setFont(Theme.DISPLAY.deriveFont(Font.BOLD, 20f));
        brand.setForeground(Theme.WHITE);
        JLabel descriptor = new JLabel("Scholarship management system");
        descriptor.setFont(Theme.SMALL);
        descriptor.setForeground(new Color(202, 219, 208));
        brandLabels.add(brand);
        brandLabels.add(Box.createVerticalStrut(3));
        brandLabels.add(descriptor);
        brandRow.add(brandLabels);
        panel.add(brandRow, BorderLayout.NORTH);

        JPanel copy = new JPanel();
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.setOpaque(false);
        JLabel statement = new JLabel(
            "<html>Manage every scholarship<br>cycle from one clear portal.</html>");
        statement.setFont(Theme.DISPLAY.deriveFont(Font.BOLD, 30f));
        statement.setForeground(Theme.WHITE);
        statement.setAlignmentX(Component.LEFT_ALIGNMENT);
        copy.add(statement);
        copy.add(Box.createVerticalStrut(17));

        JLabel description = new JLabel(
            "Find the funding. Follow your ambition.");
        description.setForeground(new Color(219, 229, 222));
        description.setFont(Theme.NORMAL);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        copy.add(description);

        JPanel messageArea = new JPanel(new GridBagLayout());
        messageArea.setOpaque(false);
        GridBagConstraints copyConstraints = new GridBagConstraints();
        copyConstraints.gridx = 0;
        copyConstraints.gridy = 0;
        copyConstraints.weighty = 1;
        copyConstraints.anchor = GridBagConstraints.WEST;
        copyConstraints.insets = new Insets(0, 0, 32, 0);
        messageArea.add(copy, copyConstraints);
        panel.add(messageArea, BorderLayout.CENTER);
        return panel;
    }
}
