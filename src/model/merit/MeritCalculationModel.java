package model.merit;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.advertise.ScholarshipAdvertisementModel;

/** Model query for the published, expired advertisements currently eligible for merit review. */
public final class MeritCalculationModel {
    private final List<ScholarshipAdvertisementModel> eligibleScholarships;

    public MeritCalculationModel(
        List<ScholarshipAdvertisementModel> advertisements,
        LocalDate today
    ) {
        if (advertisements == null) {
            throw new IllegalArgumentException("Scholarship advertisements are required.");
        }
        if (today == null) {
            throw new IllegalArgumentException("The current date is required.");
        }

        List<ScholarshipAdvertisementModel> eligible = new ArrayList<>();
        for (ScholarshipAdvertisementModel advertisement : advertisements) {
            if (advertisement != null
                && advertisement.isPublished()
                && advertisement.getApplicationDeadline() != null
                && advertisement.getApplicationDeadline().isBefore(today)) {
                eligible.add(advertisement);
            }
        }
        eligibleScholarships = Collections.unmodifiableList(eligible);
    }

    public List<ScholarshipAdvertisementModel> getEligibleScholarships() {
        return eligibleScholarships;
    }
}
