package controller.manage;

import model.advertise.ScholarshipAdvertisementModel;
import model.advertise.ScholarshipAdvertisementValidator;
import model.manage.ScholarshipAdvertisementEditModel;
import repository.DatabaseAccessException;
import repository.advertisements.ScholarshipAdvertisementRepository;
import view.manage.ManageScholarshipAdsView;
import java.util.List;

/** Controller for advertisement management: coordinates View actions and repository updates. */
public final class ManageScholarshipAdsController implements ManageScholarshipAdsView.Listener {
    private static final String NOT_AVAILABLE_MESSAGE =
        "This advertisement is no longer available. Refresh the list and try again.";

    private final ScholarshipAdvertisementRepository advertisementRepository;

    /** Controller setup: stores the repository that manages persistent advertisement Models. */
    public ManageScholarshipAdsController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    /** Controller setup: gives the management View one callback interface for loading and actions. */
    public void show() {
        new ManageScholarshipAdsView(this);
    }

    /** Controller query: provides Models to the View without exposing the repository to the UI layer. */
    @Override
    public List<ScholarshipAdvertisementModel> findAll() {
        return advertisementRepository.findAll();
    }

    /** Controller query: asks the Model repository whether the selected advertisement still exists. */
    @Override
    public boolean isStored(ScholarshipAdvertisementModel advertisement) {
        return advertisementRepository.contains(advertisement);
    }

    /** Controller action: updates the Model, persists it, and restores the old values if saving fails. */
    @Override
    public String saveChanges(
        ScholarshipAdvertisementModel selectedAdvertisement,
        ScholarshipAdvertisementEditModel updatedAdvertisement
    ) {
        if (updatedAdvertisement == null) {
            return "Updated advertisement details are missing";
        }
        String validationError = ScholarshipAdvertisementValidator.validate(
            updatedAdvertisement.getTitle(),
            updatedAdvertisement.getCategory(),
            updatedAdvertisement.getProgram(),
            updatedAdvertisement.getDescription(),
            updatedAdvertisement.getOpeningDate(),
            updatedAdvertisement.getApplicationDeadline()
        );
        if (!validationError.isEmpty()) {
            return validationError;
        }
        try {
            if (!advertisementRepository.contains(selectedAdvertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not verify the advertisement", exception);
        }
        ScholarshipAdvertisementModel previousValues = new ScholarshipAdvertisementModel(
            selectedAdvertisement.getTitle(),
            selectedAdvertisement.getCategory(),
            selectedAdvertisement.getProgram(),
            selectedAdvertisement.getDescription(),
            selectedAdvertisement.getOpeningDate(),
            selectedAdvertisement.getApplicationDeadline()
        );
        selectedAdvertisement.updateFrom(updatedAdvertisement.toAdvertisementModel());
        try {
            advertisementRepository.save(selectedAdvertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            selectedAdvertisement.updateFrom(previousValues);
            return databaseError("Could not save the changes", exception);
        }
    }

    /** Controller action: changes publication state and saves it through the Model repository. */
    @Override
    public String unpublish(ScholarshipAdvertisementModel advertisement) {
        try {
            if (!advertisementRepository.contains(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not verify the advertisement", exception);
        }
        if (!advertisement.unpublish()) {
            return "This advertisement is already unpublished.";
        }
        try {
            advertisementRepository.save(advertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            advertisement.publish();
            return databaseError("Could not unpublish the advertisement", exception);
        }
    }

    /** Controller action: republishes and persists a previously unpublished advertisement. */
    @Override
    public String republish(ScholarshipAdvertisementModel advertisement) {
        try {
            if (!advertisementRepository.contains(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not verify the advertisement", exception);
        }
        advertisement.publish();
        try {
            advertisementRepository.save(advertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            advertisement.unpublish();
            return databaseError("Could not republish the advertisement", exception);
        }
    }

    /** Controller action: removes the selected advertisement from persistent Model storage. */
    @Override
    public String delete(ScholarshipAdvertisementModel advertisement) {
        try {
            if (!advertisementRepository.contains(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
            if (!advertisementRepository.delete(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not delete the advertisement", exception);
        }
        advertisement.unpublish();
        return "";
    }

    /** Controller helper: converts persistence-layer exceptions into messages for the View. */
    private String databaseError(String action, DatabaseAccessException exception) {
        return action + ". " + exception.getMessage();
    }
}
