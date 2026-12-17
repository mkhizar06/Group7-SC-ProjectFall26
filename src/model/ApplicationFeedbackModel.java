package model;

import java.time.LocalDateTime;

public class ApplicationFeedbackModel {
    public final String trackingId;
    public final String scholarshipTitle;
    public final String category;
    public final LocalDateTime submittedAt;
    public final LocalDateTime feedbackAt;
    public final String status;
    public final String feedback;

    public ApplicationFeedbackModel(String trackingId, String scholarshipTitle, String category,
                                    LocalDateTime submittedAt, LocalDateTime feedbackAt,
                                    String status, String feedback) {
        this.trackingId = trackingId;
        this.scholarshipTitle = scholarshipTitle;
        this.category = category;
        this.submittedAt = submittedAt;
        this.feedbackAt = feedbackAt;
        this.status = status;
        this.feedback = feedback;
    }
}