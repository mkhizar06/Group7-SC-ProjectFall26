import controller.advertise.AdvertiseScholarshipController;
import controller.browse.ScholarshipAdvertisementsController;
import controller.manage.ManageScholarshipAdsController;
import model.advertise.ScholarshipAdvertisementModel;
import model.browse.ScholarshipAdvertisementFilterModel;
import model.manage.ScholarshipAdvertisementEditModel;
import model.merit.MeritCalculationModel;
import repository.DatabaseAccessException;
import repository.advertisements.InMemoryScholarshipAdvertisementRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ScholarshipAdvertisementUseCasesBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("advertise persists valid published scholarship", ScholarshipAdvertisementUseCasesBlackBoxTest::publishesValidAd);
        run("advertise rejects invalid input before persistence", ScholarshipAdvertisementUseCasesBlackBoxTest::rejectsInvalidAd);
        run("advertise validates the opening and deadline dates",
                ScholarshipAdvertisementUseCasesBlackBoxTest::rejectsInvalidDateWindows);
        run("advertise restores unpublished state after persistence failure", ScholarshipAdvertisementUseCasesBlackBoxTest::rollsBackFailedPublish);
        run("browse separates available and previous scholarships", ScholarshipAdvertisementUseCasesBlackBoxTest::filtersAvailableAndPrevious);
        run("manage edits and changes publication state", ScholarshipAdvertisementUseCasesBlackBoxTest::managesAdLifecycle);
        run("manage rolls back failed edits and unpublishes", ScholarshipAdvertisementUseCasesBlackBoxTest::rollsBackFailedChanges);
        run("manage rejects stale advertisement", ScholarshipAdvertisementUseCasesBlackBoxTest::rejectsStaleAd);
        run("merit selects published expired advertisements only", ScholarshipAdvertisementUseCasesBlackBoxTest::selectsMeritEligibleAds);
        System.out.println("Passed " + passed + " scholarship advertisement black-box tests.");
    }

    private static void publishesValidAd() {
        InMemoryScholarshipAdvertisementRepository repository = new InMemoryScholarshipAdvertisementRepository();
        ScholarshipAdvertisementModel advertisement = ad("Merit Award", "Merit-Based", "BS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(20));

        String result = new AdvertiseScholarshipController(repository).publish(advertisement);
        assertEquals("", result);
        assertTrue(advertisement.isPublished());
        assertTrue(repository.contains(advertisement));
    }

    private static void rejectsInvalidAd() {
        CountingRepository repository = new CountingRepository();
        ScholarshipAdvertisementModel invalid = ad(" ", "Merit-Based", "BS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(20));

        String result = new AdvertiseScholarshipController(repository).publish(invalid);
        assertEquals("Please enter the scholarship title", result);
        assertEquals(0, repository.saves);
        assertFalse(invalid.isPublished());
    }

    private static void rejectsInvalidDateWindows() {
        LocalDate today = LocalDate.now();
        assertDateRejected(ad("Past opening", "Need-Based", "BS",
                today.minusDays(1), today.plusDays(2)),
                "Opening date cannot be in the past");
        assertDateRejected(ad("Missing deadline", "Need-Based", "BS",
                today.plusDays(1), null), "Please select a deadline");
        assertDateRejected(ad("Deadline too early", "Need-Based", "BS",
                today.plusDays(2), today.plusDays(2)),
                "Deadline must be after the opening date");
    }

    private static void assertDateRejected(ScholarshipAdvertisementModel advertisement,
            String expectedError) {
        CountingRepository repository = new CountingRepository();
        String result = new AdvertiseScholarshipController(repository).publish(advertisement);
        assertEquals(expectedError, result);
        assertEquals(0, repository.saves);
        assertFalse(advertisement.isPublished());
    }

    private static void rollsBackFailedPublish() {
        FailingRepository repository = new FailingRepository();
        repository.failSaves = true;
        ScholarshipAdvertisementModel advertisement = ad("Need Grant", "Need-Based", "MS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(20));

        String result = new AdvertiseScholarshipController(repository).publish(advertisement);
        assertTrue(result.startsWith("Could not save the scholarship advertisement:"));
        assertFalse(advertisement.isPublished());
        assertFalse(repository.contains(advertisement));
    }

    private static void filtersAvailableAndPrevious() {
        ScholarshipAdvertisementsController availableController = new ScholarshipAdvertisementsController(
                new InMemoryScholarshipAdvertisementRepository(), false);
        ScholarshipAdvertisementsController previousController = new ScholarshipAdvertisementsController(
                new InMemoryScholarshipAdvertisementRepository(), true);
        ScholarshipAdvertisementModel current = publishedAd("Merit Award", "Merit-Based", "BS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(10));
        ScholarshipAdvertisementModel expired = publishedAd("Merit Archive", "Merit-Based", "BS",
                LocalDate.now().minusDays(20), LocalDate.now().minusDays(1));
        ScholarshipAdvertisementModel unpublished = ad("Merit Hidden", "Merit-Based", "BS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(10));
        List<ScholarshipAdvertisementModel> advertisements = List.of(current, expired, unpublished);

        List<ScholarshipAdvertisementModel> available = availableController.filter(advertisements,
                new ScholarshipAdvertisementFilterModel(" merit ", "Merit-Based", "BS",
                        null, null, false));
        List<ScholarshipAdvertisementModel> previous = previousController.filter(advertisements,
                new ScholarshipAdvertisementFilterModel("archive", "", "", null, null, true));
        assertEquals(List.of(current), available);
        assertEquals(List.of(expired), previous);
    }

    private static void managesAdLifecycle() {
        InMemoryScholarshipAdvertisementRepository repository = new InMemoryScholarshipAdvertisementRepository();
        ManageScholarshipAdsController controller = new ManageScholarshipAdsController(repository);
        ScholarshipAdvertisementModel advertisement = publishedAd("Old Title", "Need-Based", "BS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(20));
        repository.save(advertisement);

        String editResult = controller.saveChanges(advertisement, new ScholarshipAdvertisementEditModel(
                "Updated Title", "Merit-Based", "MS", "Updated description",
                LocalDate.now().plusDays(2), LocalDate.now().plusDays(30)));
        assertEquals("", editResult);
        assertEquals("Updated Title", advertisement.getTitle());
        assertEquals("Merit-Based", advertisement.getCategory());

        assertEquals("", controller.unpublish(advertisement));
        assertFalse(advertisement.isPublished());
        assertEquals("", controller.republish(advertisement));
        assertTrue(advertisement.isPublished());
        assertEquals("", controller.delete(advertisement));
        assertFalse(repository.contains(advertisement));
        assertFalse(advertisement.isPublished());
    }

    private static void rollsBackFailedChanges() {
        FailingRepository repository = new FailingRepository();
        ScholarshipAdvertisementModel advertisement = publishedAd("Stable Title", "Need-Based", "BS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(20));
        repository.save(advertisement);
        repository.failSaves = true;
        ManageScholarshipAdsController controller = new ManageScholarshipAdsController(repository);

        String editError = controller.saveChanges(advertisement, new ScholarshipAdvertisementEditModel(
                "Changed Title", "Merit-Based", "MS", "Changed description",
                LocalDate.now().plusDays(2), LocalDate.now().plusDays(30)));
        assertTrue(editError.startsWith("Could not save the changes."));
        assertEquals("Stable Title", advertisement.getTitle());

        String unpublishError = controller.unpublish(advertisement);
        assertTrue(unpublishError.startsWith("Could not unpublish the advertisement."));
        assertTrue(advertisement.isPublished());
    }

    private static void rejectsStaleAd() {
        ManageScholarshipAdsController controller = new ManageScholarshipAdsController(
                new InMemoryScholarshipAdvertisementRepository());
        ScholarshipAdvertisementModel stale = publishedAd("Removed", "Need-Based", "BS",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(20));
        String result = controller.unpublish(stale);
        assertEquals("This advertisement is no longer available. Refresh the list and try again.", result);
        assertTrue(stale.isPublished());
    }

    private static void selectsMeritEligibleAds() {
        ScholarshipAdvertisementModel expired = publishedAd("Closed Award", "Merit-Based", "BS",
                LocalDate.now().minusDays(30), LocalDate.now().minusDays(1));
        ScholarshipAdvertisementModel current = publishedAd("Open Award", "Merit-Based", "BS",
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(10));
        ScholarshipAdvertisementModel unpublished = ad("Hidden Award", "Merit-Based", "BS",
                LocalDate.now().minusDays(30), LocalDate.now().minusDays(1));

        List<ScholarshipAdvertisementModel> advertisements = new ArrayList<>(
                List.of(expired, current, unpublished));
        advertisements.add(null);
        MeritCalculationModel calculation = new MeritCalculationModel(advertisements, LocalDate.now());
        assertEquals(List.of(expired), calculation.getEligibleScholarships());
    }

    private static ScholarshipAdvertisementModel ad(String title, String category, String program,
            LocalDate openingDate, LocalDate deadline) {
        return new ScholarshipAdvertisementModel(title, category, program, "Scholarship description",
                openingDate, deadline);
    }

    private static ScholarshipAdvertisementModel publishedAd(String title, String category,
            String program, LocalDate openingDate, LocalDate deadline) {
        ScholarshipAdvertisementModel advertisement = ad(title, category, program, openingDate, deadline);
        advertisement.publish();
        return advertisement;
    }

    private static void run(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("PASS: " + name);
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

    private static class CountingRepository extends InMemoryScholarshipAdvertisementRepository {
        private int saves;

        @Override
        public void save(ScholarshipAdvertisementModel advertisement) {
            saves++;
            super.save(advertisement);
        }
    }

    private static final class FailingRepository extends InMemoryScholarshipAdvertisementRepository {
        private boolean failSaves;

        @Override
        public void save(ScholarshipAdvertisementModel advertisement) {
            if (failSaves) throw new DatabaseAccessException("simulated storage failure");
            super.save(advertisement);
        }
    }
}
