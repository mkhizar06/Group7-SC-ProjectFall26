package controller;

import model.User;
import model.UserAccount;
import repository.UserRepository;

import java.util.Locale;

public class LoginController {
    private static final int MAX_ATTEMPTS = 3;
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$";

    private final UserRepository userRepository;
    private int failedAttempts;

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LoginResult login(String emailInput, String password, String selectedRole) {
        if (failedAttempts >= MAX_ATTEMPTS) {
            return new LoginResult(null,
                    "Too many failed attempts. Restart the application.", true);
        }

        String email = emailInput.trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty() || password.isEmpty()) {
            return new LoginResult(null, "Please enter your email and password", false);
        }
        if (!email.matches(EMAIL_PATTERN)) {
            return new LoginResult(null, "Please enter a valid email address", false);
        }

        UserAccount account = userRepository.findByEmail(email).orElse(null);
        if (account == null || !account.passwordMatches(password)
                || !account.getUser().role.equals(selectedRole)) {
            failedAttempts++;
            int attemptsLeft = MAX_ATTEMPTS - failedAttempts;
            return new LoginResult(null,
                    "Invalid credentials. Attempts left: " + attemptsLeft,
                    attemptsLeft == 0);
        }

        failedAttempts = 0;
        return new LoginResult(account.getUser(), " ", false);
    }

    public static final class LoginResult {
        public final User user;
        public final String message;
        public final boolean locked;

        private LoginResult(User user, String message, boolean locked) {
            this.user = user;
            this.message = message;
            this.locked = locked;
        }

        public boolean succeeded() {
            return user != null;
        }
    }
}