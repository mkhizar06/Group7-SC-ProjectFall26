package controller;

import model.UserModel;
import model.UserAccountModel;
import repository.UserRepository;

import java.util.Locale;

public class LoginController {
    private static final int MAX_ATTEMPTS = 3;
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.qau\\.edu\\.pk$";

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

        String email = normalizeEmail(emailInput);
        if (email.isEmpty() || password.isEmpty()) {
            return new LoginResult(null, "Please enter your email and password", false);
        }
        if (!isValidEmail(email)) {
            return new LoginResult(null,
                    "Use a university email ending in .qau.edu.pk", false);
        }

        UserAccountModel account;
        try {
            account = userRepository.findByEmail(email).orElse(null);
        } catch (IllegalStateException exception) {
            return new LoginResult(null, exception.getMessage(), false);
        }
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

    public static String normalizeEmail(String emailInput) {
        return emailInput == null ? "" : emailInput.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches(EMAIL_PATTERN);
    }

    public static final class LoginResult {
        public final UserModel user;
        public final String message;
        public final boolean locked;

        private LoginResult(UserModel user, String message, boolean locked) {
            this.user = user;
            this.message = message;
            this.locked = locked;
        }

        public boolean succeeded() {
            return user != null;
        }
    }
}