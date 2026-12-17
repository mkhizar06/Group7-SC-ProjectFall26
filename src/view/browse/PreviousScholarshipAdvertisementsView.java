package view.browse;

public class PreviousScholarshipAdvertisementsView extends ScholarshipAdvertisementsView {
    /** View constructor: configures the shared list to show previous ads using its Controller callback. */
    public PreviousScholarshipAdvertisementsView(
        AdvertisementLoader advertisementLoader,
        AdvertisementFilter advertisementFilter
    ) {
        super(true, advertisementLoader, advertisementFilter);
    }
}
