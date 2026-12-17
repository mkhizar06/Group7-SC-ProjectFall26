package controller.merit;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import model.merit.MeritCalculationModel;
import repository.DatabaseAccessException;
import repository.advertisements.ScholarshipAdvertisementRepository;
import view.merit.CalculateMeritView;

/** Controller for merit calculation: selects eligible Model data before opening its View. */
public final class CalculateMeritController {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    /** Controller setup: receives the repository used to load scholarship Models. */
    public CalculateMeritController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    /** Controller action: loads advertisements and passes the merit Model's eligible set to the View. */
    public void show() {
        try {
            MeritCalculationModel calculation = new MeritCalculationModel(
                advertisementRepository.findAll(),
                LocalDate.now()
            );
            new CalculateMeritView(calculation.getEligibleScholarships());
        } catch (DatabaseAccessException exception) {
            JOptionPane.showMessageDialog(
                null,
                "Could not load scholarship advertisements: " + exception.getMessage(),
                "Database error",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
