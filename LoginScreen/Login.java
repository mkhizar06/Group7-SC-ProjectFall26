
import javax.swing.*; // Provides GUI components like buttons, labels, and text fields
import java.awt.*;   // Provides layouts, spacing, and positioning tools
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import Source.ScreenLauncher;  // Utility class to open screens in their own window
import Theme.Theme; // Provides colors, fonts, and styling methods for consistent look and feel



// Login class creates the "Login" screen
// (same layout style as ApplyForScholarship: BorderLayout + GridBagLayout form)
public class Login extends JPanel {

    // Simple holder for a logged-in user. MainFrame receives this after a successful login.
    public static class User {
        public final String email;
        public final String role;               // "Student" or "Admin"
        public final String name;
        public final String registrationNumber; // null for admins

        public User(String email, String role, String name, String registrationNumber)
        {
            this.email = email;
            this.role = role;
            this.name = name;
            this.registrationNumber = registrationNumber;
        }
    }

    // ---------- TEMPORARY demo data ----------
    private static final Map<String, String[]> DEMO_USERS = new HashMap<String, String[]>();
    static {
        // email -> { password, role, name, registrationNumber }
        DEMO_USERS.put("student@qau.edu.pk",
                new String[] { "student123", "Student", "Demo Student", "04072413008" });
        DEMO_USERS.put("admin@qau.edu.pk",
                new String[] { "admin123", "Admin", "Scholarship Admin", null });
    }

    private static final int MAX_ATTEMPTS = 3;
    private int failedAttempts = 0;

    public Login() {
        this(user -> {});
    }

    // onSuccess is called with the User object when the credentials are correct
    public Login(Consumer<User> onSuccess) {
        // Install defaults before creating the login controls.
        Theme.install();
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        // Heading at the top of the window
        JLabel heading = new JLabel("Login", SwingConstants.CENTER);
        Theme.styleHeading(heading);

        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
            );

        // Panel to hold the form components
        JPanel formPanel = new JPanel(new GridBagLayout());
        Theme.styleCard(formPanel);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ---------- Role (radio buttons, same idea as Category in ApplyForScholarship) ----------
        JLabel roleLabel = new JLabel("Login as:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(roleLabel, gbc);

        JPanel rolePanel = new JPanel();
        JRadioButton studentButton = new JRadioButton("Student");
        JRadioButton adminButton = new JRadioButton("Admin");
        ButtonGroup roleGroup = new ButtonGroup(); // Only one can be selected
        roleGroup.add(studentButton);
        roleGroup.add(adminButton);
        studentButton.setSelected(true);
        rolePanel.add(studentButton);
        rolePanel.add(adminButton);
        gbc.gridx = 1;
        formPanel.add(rolePanel, gbc);

        // ---------- Email ----------
        JLabel emailLabel = new JLabel("University Email:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(emailLabel, gbc);
        JTextField emailField = new JTextField(20);
        Theme.styleInput(emailField);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        // ---------- Password (characters are hidden) ----------
        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(passwordLabel, gbc);
        JPasswordField passwordField = new JPasswordField(20);
        Theme.styleInput(passwordField);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        // Show/hide password
        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(true);
        char defaultEcho = passwordField.getEchoChar();
        showPassword.addActionListener(e ->
            passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : defaultEcho)
        );
        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(showPassword, gbc);

        // Inline message area for errors
        JLabel messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(180, 30, 30));
        gbc.gridx = 1;
        gbc.gridy = 4;
        formPanel.add(messageLabel, gbc);

        // Centers the form inside the window
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(Theme.BACKGROUND);
        centerWrapper.add(formPanel);
        add(centerWrapper, BorderLayout.CENTER);

        // ---------- Buttons at the bottom ----------
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton loginButton = new JButton("Login");
        JButton clearButton = new JButton("Clear");
        Theme.styleButton(loginButton);
        // Keep the reset action visually secondary to signing in.
        Theme.styleQuietButton(clearButton);
        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Runs when Clear is clicked
        clearButton.addActionListener(e -> {
            emailField.setText("");
            passwordField.setText("");
            messageLabel.setText(" ");
        });

        // Runs when Login is clicked
        Runnable doLogin = () -> {
            String email = emailField.getText().trim().toLowerCase(Locale.ROOT);
            char[] passChars = passwordField.getPassword();
            String password = new String(passChars);
            java.util.Arrays.fill(passChars, '0'); // wipe the password from memory

            // Required fields
            if (email.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please enter your email and password");
                return;
            }
            // Basic email format check
            // (to force university emails only, also check email.endsWith("@qau.edu.pk"))
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$")) {
                messageLabel.setText("Please enter a valid email address");
                return;
            }
            // Too many wrong attempts
            if (failedAttempts >= MAX_ATTEMPTS) {
                messageLabel.setText("Too many failed attempts. Restart the application.");
                loginButton.setEnabled(false);
                return;
            }

            String selectedRole = studentButton.isSelected() ? "Student" : "Admin";
            String[] record = DEMO_USERS.get(email);

            // Same message for wrong email OR wrong password (does not reveal which one)
            if (record == null || !record[0].equals(password) || !record[1].equals(selectedRole)) {
                failedAttempts++;
                int left = MAX_ATTEMPTS - failedAttempts;
                messageLabel.setText("Invalid credentials. Attempts left: " + left);
                passwordField.setText("");
                if (left == 0) loginButton.setEnabled(false);
                return;
            }

            // Success
            failedAttempts = 0;
            messageLabel.setText(" ");
            emailField.setText("");
            passwordField.setText("");
            onSuccess.accept(new User(email, record[1], record[2], record[3]));
        };

        loginButton.addActionListener(e -> doLogin.run());
        passwordField.addActionListener(e -> doLogin.run()); // Enter key submits
        emailField.addActionListener(e -> passwordField.requestFocus());
    }

            public static void main(String[] args)
            {
                ScreenLauncher.show("Login", new Login(user ->
                JOptionPane.showMessageDialog(null,
                "Login OK: " + user.name + " (" + user.role + ")")));
            }
}
