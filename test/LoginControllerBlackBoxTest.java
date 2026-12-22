import controller.LoginController;
import model.UserAccountModel;
import model.UserModel;
import repository.UserRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class LoginControllerBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("missing credentials are rejected", LoginControllerBlackBoxTest::rejectsMissingCredentials);
        run("malformed email is rejected", LoginControllerBlackBoxTest::rejectsMalformedEmail);
        run("email must use a university subdomain", LoginControllerBlackBoxTest::rejectsNonUniversityEmail);
        run("unknown account is rejected", LoginControllerBlackBoxTest::rejectsUnknownAccount);
        run("password and role must both match", LoginControllerBlackBoxTest::checksPasswordAndRole);
        run("valid login normalizes email", LoginControllerBlackBoxTest::acceptsNormalizedEmail);
        run("third failed attempt locks login", LoginControllerBlackBoxTest::locksAfterThreeFailures);
        run("successful login resets failed attempts", LoginControllerBlackBoxTest::successResetsFailedAttempts);
        run("repository errors are shown without counting an attempt",
                LoginControllerBlackBoxTest::reportsRepositoryFailure);
        if ("1".equals(System.getenv("RUN_DATABASE_INTEGRATION_TESTS"))) {
            run("XAMPP database rejects an unknown account",
                    LoginControllerBlackBoxTest::databaseRejectsUnknownAccount);
        } else {
            System.out.println("SKIP: XAMPP database integration (set RUN_DATABASE_INTEGRATION_TESTS=1)");
        }
        System.out.println("Passed " + passed + " login black-box tests.");
    }

    private static void rejectsMissingCredentials() {
        FakeUserRepository repository = new FakeUserRepository();
        repository.add("student@student.qau.edu.pk", "Student", "secret");
        LoginController controller = new LoginController(repository);

        LoginController.LoginResult result = controller.login(" ", "secret", "Student");
        assertFalse(result.succeeded());
        assertEquals("Please enter your email and password", result.message);
        assertEquals(0, repository.lookups);

        result = controller.login("student@student.qau.edu.pk", "", "Student");
        assertFalse(result.succeeded());
        assertEquals("Please enter your email and password", result.message);
        assertEquals(0, repository.lookups);
    }

    private static void rejectsMalformedEmail() {
        FakeUserRepository repository = new FakeUserRepository();
        LoginController.LoginResult result = new LoginController(repository)
                .login("student-at-example", "secret", "Student");

        assertFalse(result.succeeded());
        assertEquals("Use a university email ending in .qau.edu.pk", result.message);
        assertEquals(0, repository.lookups);
    }

    private static void rejectsNonUniversityEmail() {
        FakeUserRepository repository = new FakeUserRepository();
        LoginController.LoginResult result = new LoginController(repository)
            .login("student@example.edu", "secret", "Student");

        assertFalse(result.succeeded());
        assertEquals("Use a university email ending in .qau.edu.pk", result.message);
        assertEquals(0, repository.lookups);
        assertTrue(LoginController.isValidEmail("student@student.qau.edu.pk"));
        assertTrue(LoginController.isValidEmail("staff.member@division.staff.qau.edu.pk"));
        assertFalse(LoginController.isValidEmail("student@qau.edu.pk"));
    }

    private static void rejectsUnknownAccount() {
        LoginController.LoginResult result = new LoginController(new FakeUserRepository())
                .login("missing@student.qau.edu.pk", "secret", "Student");

        assertFalse(result.succeeded());
        assertEquals("Invalid credentials. Attempts left: 2", result.message);
        assertFalse(result.locked);
    }

    private static void checksPasswordAndRole() {
        FakeUserRepository repository = new FakeUserRepository();
        repository.add("student@student.qau.edu.pk", "Student", "secret");
        LoginController controller = new LoginController(repository);

        LoginController.LoginResult wrongPassword = controller.login(
                "student@student.qau.edu.pk", "incorrect", "Student");
        assertEquals("Invalid credentials. Attempts left: 2", wrongPassword.message);

        LoginController.LoginResult wrongRole = controller.login(
                "student@student.qau.edu.pk", "secret", "Admin");
        assertEquals("Invalid credentials. Attempts left: 1", wrongRole.message);
    }

    private static void acceptsNormalizedEmail() {
        FakeUserRepository repository = new FakeUserRepository();
        repository.add("student@student.qau.edu.pk", "Student", "secret");
        LoginController.LoginResult result = new LoginController(repository)
                .login("  STUDENT@STUDENT.QAU.EDU.PK  ", "secret", "Student");

        assertTrue(result.succeeded());
        assertEquals("student@student.qau.edu.pk", result.user.email);
        assertEquals(" ", result.message);
        assertFalse(result.locked);
    }

    private static void locksAfterThreeFailures() {
        FakeUserRepository repository = new FakeUserRepository();
        repository.add("student@student.qau.edu.pk", "Student", "secret");
        LoginController controller = new LoginController(repository);

        assertEquals("Invalid credentials. Attempts left: 2",
                controller.login("student@student.qau.edu.pk", "wrong", "Student").message);
        assertEquals("Invalid credentials. Attempts left: 1",
                controller.login("student@student.qau.edu.pk", "wrong", "Student").message);
        LoginController.LoginResult thirdFailure = controller.login(
                "student@student.qau.edu.pk", "wrong", "Student");
        assertEquals("Invalid credentials. Attempts left: 0", thirdFailure.message);
        assertTrue(thirdFailure.locked);

        LoginController.LoginResult afterLock = controller.login(
                "student@student.qau.edu.pk", "secret", "Student");
        assertEquals("Too many failed attempts. Restart the application.", afterLock.message);
        assertTrue(afterLock.locked);
        assertEquals(3, repository.lookups);
    }

    private static void successResetsFailedAttempts() {
        FakeUserRepository repository = new FakeUserRepository();
        repository.add("student@student.qau.edu.pk", "Student", "secret");
        LoginController controller = new LoginController(repository);

        controller.login("student@student.qau.edu.pk", "wrong", "Student");
        controller.login("student@student.qau.edu.pk", "wrong", "Student");
        assertTrue(controller.login("student@student.qau.edu.pk", "secret", "Student").succeeded());

        LoginController.LoginResult nextFailure = controller.login(
                "student@student.qau.edu.pk", "wrong", "Student");
        assertEquals("Invalid credentials. Attempts left: 2", nextFailure.message);
    }

    private static void reportsRepositoryFailure() {
        FakeUserRepository repository = new FakeUserRepository();
        repository.failure = new IllegalStateException("database unavailable");
        LoginController controller = new LoginController(repository);

        LoginController.LoginResult unavailable = controller.login(
                "student@student.qau.edu.pk", "secret", "Student");
        assertEquals("database unavailable", unavailable.message);
        assertFalse(unavailable.succeeded());

        repository.failure = null;
        LoginController.LoginResult nextFailure = controller.login(
                "student@student.qau.edu.pk", "wrong", "Student");
        assertEquals("Invalid credentials. Attempts left: 2", nextFailure.message);
    }

    private static void databaseRejectsUnknownAccount() {
        String email = "blackbox-" + UUID.randomUUID().toString().replace("-", "")
                + "@example.invalid";
        LoginController.LoginResult result = new LoginController(new UserRepository())
                .login(email, "not-a-real-password", "Student");

        assertFalse(result.succeeded());
        assertEquals("Invalid credentials. Attempts left: 2", result.message);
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
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static final class FakeUserRepository extends UserRepository {
        private final Map<String, UserAccountModel> accounts = new HashMap<>();
        private int lookups;
        private IllegalStateException failure;

        private FakeUserRepository() {
            super("unused", "unused", "unused");
        }

        private void add(String email, String role, String password) {
            UserModel user = new UserModel(email, role, "Test Student", "TEST-001");
            accounts.put(email, new UserAccountModel(user, model.PasswordHasher.hash(password)));
        }

        @Override
        public Optional<UserAccountModel> findByEmail(String email) {
            lookups++;
            if (failure != null) throw failure;
            return Optional.ofNullable(accounts.get(email));
        }
    }
}