package model.review;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Model data for an application displayed in the administrator review workflow. */
public final class ScholarshipApplicationModel {
    private final long applicationId;
    private final String trackingId;
    private final String scholarshipTitle;
    private final String status;
    private final String studentName;
    private final String registrationNumber;
    private final String department;
    private final String semester;
    private final String scholarshipHolder;
    private final String fatherName;
    private final String contact;
    private final String address;
    private final String cnic;
    private final String earlierFeedback;
    private final List<String> documentReferences;

    public ScholarshipApplicationModel(
        long applicationId,
        String trackingId,
        String scholarshipTitle,
        String status,
        String studentName,
        String registrationNumber,
        String department,
        String semester,
        String scholarshipHolder,
        String fatherName,
        String contact,
        String address,
        String cnic,
        String earlierFeedback,
        List<String> documentReferences
    ) {
        if (applicationId <= 0) {
            throw new IllegalArgumentException("Application ID must be positive.");
        }
        if (documentReferences == null) {
            throw new IllegalArgumentException("Document references are required.");
        }
        this.applicationId = applicationId;
        this.trackingId = trackingId;
        this.scholarshipTitle = scholarshipTitle;
        this.status = status;
        this.studentName = studentName;
        this.registrationNumber = registrationNumber;
        this.department = department;
        this.semester = semester;
        this.scholarshipHolder = scholarshipHolder;
        this.fatherName = fatherName;
        this.contact = contact;
        this.address = address;
        this.cnic = cnic;
        this.earlierFeedback = earlierFeedback;
        this.documentReferences = Collections.unmodifiableList(
            new ArrayList<>(documentReferences)
        );
    }

    public long getApplicationId() {
        return applicationId;
    }

    public String getTrackingId() {
        return trackingId;
    }

    public String getScholarshipTitle() {
        return scholarshipTitle;
    }

    public String getStatus() {
        return status;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getDepartment() {
        return department;
    }

    public String getSemester() {
        return semester;
    }

    public String getScholarshipHolder() {
        return scholarshipHolder;
    }

    public String getFatherName() {
        return fatherName;
    }

    public String getContact() {
        return contact;
    }

    public String getAddress() {
        return address;
    }

    public String getCnic() {
        return cnic;
    }

    public String getEarlierFeedback() {
        return earlierFeedback;
    }

    public List<String> getDocumentReferences() {
        return documentReferences;
    }
}
