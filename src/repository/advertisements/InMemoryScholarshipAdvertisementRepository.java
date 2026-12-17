package repository.advertisements;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.advertise.ScholarshipAdvertisementModel;

public class InMemoryScholarshipAdvertisementRepository
        implements ScholarshipAdvertisementRepository {
    private final List<ScholarshipAdvertisementModel> advertisements = new ArrayList<>();

    /** Test/development Model storage: returns a read-only snapshot for controllers and Views. */
    @Override
    public List<ScholarshipAdvertisementModel> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(advertisements));
    }

    /** Test/development Model storage: checks whether this instance is in the in-memory collection. */
    @Override
    public boolean contains(ScholarshipAdvertisementModel advertisement) {
        return advertisements.contains(advertisement);
    }

    /** Test/development Model storage: adds an advertisement if it is not already present. */
    @Override
    public void save(ScholarshipAdvertisementModel advertisement) {
        if (advertisement != null && !advertisements.contains(advertisement)) {
            advertisements.add(advertisement);
        }
    }

    /** Test/development Model storage: removes an advertisement and reports whether it was present. */
    @Override
    public boolean delete(ScholarshipAdvertisementModel advertisement) {
        return advertisements.remove(advertisement);
    }
}
