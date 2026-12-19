import controller.ScholarshipController;
import model.ScholarshipModel;
import repository.ScholarshipRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class StudentScholarshipBrowseBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("browse loads active scholarships and filters by category, program, and search",
                StudentScholarshipBrowseBlackBoxTest::filtersScholarships);
        run("browse uses sample scholarships when database is unavailable",
                StudentScholarshipBrowseBlackBoxTest::usesSampleFallback);
        run("visible results are returned as a defensive copy",
                StudentScholarshipBrowseBlackBoxTest::protectsVisibleResults);
        System.out.println("Passed " + passed + " student scholarship browse black-box tests.");
    }

    private static void filtersScholarships() {
        FakeScholarshipRepository repository = new FakeScholarshipRepository();
        repository.active.add(scholarship(1, "Need Support", "Need", "BS"));
        repository.active.add(scholarship(2, "Merit Award", "Merit", "MS/MPhil"));
        repository.active.add(scholarship(3, "Need Research Grant", "Need", "PhD"));
        ScholarshipController controller = new ScholarshipController(repository);

        assertEquals(3, controller.refresh().size());
        assertEquals("Loaded 3 active scholarship(s).", controller.getStatusMessage());
        List<ScholarshipModel> matches = controller.setFilters("Need", "BS", "  SUPPORT ");
        assertEquals(List.of(repository.active.get(0)), matches);
    }

    private static void usesSampleFallback() {
        FakeScholarshipRepository repository = new FakeScholarshipRepository();
        repository.failure = new SQLException("offline");
        ScholarshipController controller = new ScholarshipController(repository);

        List<ScholarshipModel> results = controller.refresh();
        assertEquals(2, results.size());
        assertTrue(controller.getStatusMessage().contains("Database unavailable - showing sample data."));
        assertEquals("Need-Based BS Aid", results.get(0).title);
    }

    private static void protectsVisibleResults() {
        FakeScholarshipRepository repository = new FakeScholarshipRepository();
        repository.active.add(scholarship(1, "Need Support", "Need", "BS"));
        ScholarshipController controller = new ScholarshipController(repository);
        controller.refresh();
        List<ScholarshipModel> visible = controller.getVisibleScholarships();
        visible.clear();
        assertEquals(1, controller.getVisibleScholarships().size());
    }

    private static ScholarshipModel scholarship(int id, String title, String category, String program) {
        return new ScholarshipModel(id, title, category, program, "Description", "Eligible students",
                10000, LocalDate.now(), LocalDate.now().plusDays(20));
    }

    private static void run(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("PASS: " + name);
    }

    private static void assertTrue(boolean condition) {
        if (!condition) throw new AssertionError("expected true");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static final class FakeScholarshipRepository extends ScholarshipRepository {
        private final List<ScholarshipModel> active = new ArrayList<>();
        private SQLException failure;

        @Override
        public List<ScholarshipModel> findActive() throws SQLException {
            if (failure != null) throw failure;
            return new ArrayList<>(active);
        }

        @Override
        public List<ScholarshipModel> findDemoScholarships() {
            return List.of(scholarship(10, "Need-Based BS Aid", "Need", "BS"),
                    scholarship(11, "Merit Excellence Award", "Merit", "MS/MPhil"));
        }
    }
}
