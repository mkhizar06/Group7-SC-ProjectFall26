package controller.review;

import view.review.ReviewApplicationsView;

/** Controller for the review-applications use case; currently opens the screen without application data. */
public final class ReviewApplicationsController {
    /** Controller action: opens the review screen; application data integration is a later step. */
    public void show() {
        new ReviewApplicationsView();
    }
}
