
package LoginScreen;

import javax.swing.*; // Provides GUI components like buttons, labels, and text fields
import java.awt.*;   // Provides layouts, spacing, and positioning tools
import java.util.function.Consumer;
import controller.LoginController;
import model.User;
import repository.UserRepository;
import Source.ScreenLauncher;  // Utility class to open screens in their own window
import Theme.Theme; // Provides colors, fonts, and styling methods for consistent look and feel



// Login class creates the "Login" screen
// (same layout style as ApplyForScholarship: BorderLayout + GridBagLayout form)
public class Login extends JPanel {

    public Login() {
        this(user -> {});
    }

    // onSuccess is called with the User object when the credentials are correct
    public Login(Consumer<User> onSuccess) {
        this(onSuccess, new LoginController(new UserRepository()));
    }

    public Login(Consumer<User> onSuccess, LoginController controller) {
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
            String email = emailField.getText();
            char[] passChars = passwordField.getPassword();
            String password = new String(passChars);
            java.util.Arrays.fill(passChars, '0'); // wipe the password from memory
            String selectedRole = studentButton.isSelected() ? "Student" : "Admin";
            LoginController.LoginResult result = controller.login(email, password, selectedRole);
            messageLabel.setText(result.message);
            if (!result.succeeded()) {
                passwordField.setText("");
                loginButton.setEnabled(!result.locked);
                return;
            }

            messageLabel.setText(" ");
            emailField.setText("");
            passwordField.setText("");
            onSuccess.accept(result.user);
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
