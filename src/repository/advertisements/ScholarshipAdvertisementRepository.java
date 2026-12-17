package repository.advertisements;

import java.util.List;
import model.advertise.ScholarshipAdvertisementModel;

/** MVC Model persistence boundary: controllers use this contract without depending on a storage engine. */
public interface ScholarshipAdvertisementRepository {
    /** Model persistence contract: reads all advertisements for controllers and Views. */
    List<ScholarshipAdvertisementModel> findAll();

    /** Model persistence contract: checks whether an advertisement is still stored. */
    boolean contains(ScholarshipAdvertisementModel advertisement);

    /** Model persistence contract: saves a new or changed advertisement; throws if persistence fails. */
    void save(ScholarshipAdvertisementModel advertisement);

    /** Model persistence contract: deletes an advertisement and reports whether a row was removed. */
    boolean delete(ScholarshipAdvertisementModel advertisement);
}
