import controller.SignupController;
import model.PasswordHasher;
import repository.UserRepository;

import java.util.Optional;

public final class SignupControllerBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("valid signup normalizes email", SignupControllerBlackBoxTest::createsStudent);
        run("required name is validated", SignupControllerBlackBoxTest::requiresName);
        run("invalid email is rejected", SignupControllerBlackBoxTest::rejectsInvalidEmail);
        run("registration number format is validated",
                SignupControllerBlackBoxTest::validatesRegistrationNumber);
        run("password length and confirmation are validated",
                SignupControllerBlackBoxTest::validatesPassword);
        run("duplicate email is rejected", SignupControllerBlackBoxTest::rejectsDuplicateEmail);
        run("password hashes fit the existing database column and verify",
                SignupControllerBlackBoxTest::hashesPassword);
        run("imported 21-byte password hashes verify",
                SignupControllerBlackBoxTest::verifiesLegacyHash);
        run("initial admin can be created only once",
            SignupControllerBlackBoxTest::createsInitialAdminOnlyOnce);
        System.out.println("Passed " + passed + " signup black-box tests.");
    }

    private static void createsStudent() {
        FakeUserRepository repository = new FakeUserRepository();
        SignupController.SignupResult result = new SignupController(repository).signup(
                "  Test Student ", "  STUDENT@student.qau.edu.pk ", "  2026-BCS-001  ",
                "strongpass1", "strongpass1");

        assertTrue(result.succeeded);
        assertEquals("Account created. You can now log in.", result.message);
        assertEquals("Test Student", repository.name);
        assertEquals("student@student.qau.edu.pk", repository.email);
        assertEquals("2026-BCS-001", repository.registrationNumber);
        assertEquals("strongpass1", repository.password);
        assertEquals(1, repository.createCalls);
    }

    private static void requiresName() {
        FakeUserRepository repository = new FakeUserRepository();
        SignupController.SignupResult result = signup(repository, " ",
                "student@student.qau.edu.pk", "2026-BCS-001", "strongpass1", "strongpass1");

        assertFalse(result.succeeded);
        assertEquals("Please enter your full name.", result.message);
        assertEquals(0, repository.createCalls);
    }

    private static void rejectsInvalidEmail() {
        FakeUserRepository repository = new FakeUserRepository();
        SignupController.SignupResult result = signup(repository, "Test Student",
            "student@example.edu", "2026-BCS-001", "strongpass1", "strongpass1");

        assertFalse(result.succeeded);
        assertEquals(0, repository.createCalls);

        result = signup(repository, "Test Student", "student@@student.qau.edu.pk",
            "2026-BCS-001", "strongpass1", "strongpass1");
        assertFalse(result.succeeded);
        assertEquals(0, repository.createCalls);
    }

    private static void validatesRegistrationNumber() {
        FakeUserRepository repository = new FakeUserRepository();
        SignupController.SignupResult result = signup(repository, "Test Student",
                "student@student.qau.edu.pk", "2026 BCS 001", "strongpass1", "strongpass1");

        assertFalse(result.succeeded);
        assertEquals(0, repository.createCalls);
    }

    private static void validatesPassword() {
        FakeUserRepository repository = new FakeUserRepository();
        SignupController.SignupResult tooShort = signup(repository, "Test Student",
                "student@student.qau.edu.pk", "2026-BCS-001", "short", "short");
        assertFalse(tooShort.succeeded);
        assertEquals(0, repository.createCalls);

        SignupController.SignupResult mismatch = signup(repository, "Test Student",
                "student@student.qau.edu.pk", "2026-BCS-001", "strongpass1", "strongpass2");
        assertFalse(mismatch.succeeded);
        assertEquals("Passwords do not match.", mismatch.message);
        assertEquals(0, repository.createCalls);
    }

    private static void rejectsDuplicateEmail() {
        FakeUserRepository repository = new FakeUserRepository();
        repository.createResult = false;
        SignupController.SignupResult result = signup(repository, "Test Student",
                "student@student.qau.edu.pk", "2026-BCS-001", "strongpass1", "strongpass1");

        assertFalse(result.succeeded);
        assertEquals("An account with this email or registration number already exists.", result.message);
    }

    private static void hashesPassword() {
        String hashed = PasswordHasher.hash("strongpass1");
        assertTrue(hashed.length() <= 50);
        assertTrue(PasswordHasher.matches("strongpass1", hashed));
        assertFalse(PasswordHasher.matches("wrongpass1", hashed));
        assertFalse(PasswordHasher.matches("legacy-password", "legacy-password"));
    }

    private static void verifiesLegacyHash() {
        String legacyHash = "v1$AAECAwQFBgcICQoL$934Cj-dtIjwl-T-o8hpbC4E0HTBp";
        assertTrue(PasswordHasher.matches("legacy21-password", legacyHash));
        assertFalse(PasswordHasher.matches("wrong-password", legacyHash));
    }

    private static void createsInitialAdminOnlyOnce() {
        FakeUserRepository repository = new FakeUserRepository();
        SignupController controller = new SignupController(repository);
        assertTrue(controller.isInitialAdminSetupAvailable());

        SignupController.SignupResult invalidEmail = controller.setupInitialAdmin("Site Admin",
            "admin@example.edu", "STAFF-001", "strongpass1", "strongpass1");
        assertFalse(invalidEmail.succeeded);
        assertEquals(0, repository.adminCreateCalls);

        SignupController.SignupResult created = controller.setupInitialAdmin("Site Admin",
            "admin@staff.qau.edu.pk", "STAFF-001", "strongpass1", "strongpass1");
        assertTrue(created.succeeded);
        assertEquals("Administrator account created. Sign in as Admin.", created.message);
        assertEquals(1, repository.adminCreateCalls);
        assertFalse(controller.isInitialAdminSetupAvailable());

        SignupController.SignupResult secondAttempt = controller.setupInitialAdmin("Another Admin",
            "another@staff.qau.edu.pk", "STAFF-002", "strongpass1", "strongpass1");
        assertFalse(secondAttempt.succeeded);
        assertEquals(1, repository.adminCreateCalls);
    }

    private static SignupController.SignupResult signup(FakeUserRepository repository,
            String name, String email, String registrationNumber, String password,
            String confirmation) {
        return new SignupController(repository).signup(
                name, email, registrationNumber, password, confirmation);
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (AssertionError error) {
            throw new AssertionError("FAIL: " + name + ": " + error.getMessage(), error);
        }
    }

    private static void assertTrue(boolean condition) {
        if (!condition) throw new AssertionError("expected true");
    }

    private static void assertFalse(boolean condition) {
        if (condition) throw new AssertionError("expected false");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static final class FakeUserRepository extends UserRepository {
        private String name;
        private String email;
        private String password;
        private String registrationNumber;
        private boolean createResult = true;
        private int createCalls;
        private int adminCreateCalls;
        private boolean adminExists;

        private FakeUserRepository() {
            super("unused", "unused", "unused");
        }

        @Override
        public boolean createStudent(String name, String email, String password,
                String registrationNumber) {
            createCalls++;
            this.name = name;
            this.email = email;
            this.password = password;
            this.registrationNumber = registrationNumber;
            return createResult;
        }

        @Override
        public boolean hasAdminAccount() {
            return adminExists;
        }

        @Override
        public boolean createInitialAdmin(String name, String email, String password,
                String registrationNumber) {
            if (adminExists) return false;
            adminCreateCalls++;
            adminExists = true;
            return true;
        }

        @Override
        public Optional<model.UserAccountModel> findByEmail(String email) {
            return Optional.empty();
        }
    }
}