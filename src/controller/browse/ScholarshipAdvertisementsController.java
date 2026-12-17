package controller.browse;

import java.time.LocalDate;
import java.util.List;
import model.browse.ScholarshipAdvertisementFilterModel;
import model.advertise.ScholarshipAdvertisementModel;
import repository.advertisements.ScholarshipAdvertisementRepository;
import view.browse.PreviousScholarshipAdvertisementsView;
import view.browse.ScholarshipAdvertisementsView;

/** Controller for available/previous listing use cases; supplies repository data to the chosen View. */
public final class ScholarshipAdvertisementsController
        implements ScholarshipAdvertisementsView.AdvertisementFilter {
    private final ScholarshipAdvertisementRepository advertisementRepository;
    private final boolean showPreviousAdvertisements;

    /** Controller setup: records the shared data source and whether expired ads should be shown. */
    public ScholarshipAdvertisementsController(
        ScholarshipAdvertisementRepository advertisementRepository,
        boolean showPreviousAdvertisements
    ) {
        this.advertisementRepository = advertisementRepository;
        this.showPreviousAdvertisements = showPreviousAdvertisements;
    }

    /** Controller action: selects the list View and gives it a callback back to this Controller. */
    public void show() {
        if (showPreviousAdvertisements) {
            new PreviousScholarshipAdvertisementsView(
                this::loadAdvertisements,
                this::filter
            );
        } else {
            new ScholarshipAdvertisementsView(
                this::loadAdvertisements,
                this::filter
            );
        }
    }

    /** Controller query: retrieves Models from the repository when the View initially loads or refreshes. */
    private List<ScholarshipAdvertisementModel> loadAdvertisements() {
        return advertisementRepository.findAll();
    }

    @Override
    public List<ScholarshipAdvertisementModel> filter(
        List<ScholarshipAdvertisementModel> advertisements,
        ScholarshipAdvertisementFilterModel filter
    ) {
        return filter.filter(advertisements, LocalDate.now());
    }
}
