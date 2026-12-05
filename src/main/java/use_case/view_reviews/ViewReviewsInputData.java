package use_case.view_reviews;

import java.util.List;

/** Food trucks whose saved reviews should be loaded. */
public record ViewReviewsInputData(List<String> truckNames) {
    /** Copies truck names to prevent changes while a request is being processed. */
    public ViewReviewsInputData {
        truckNames = List.copyOf(truckNames);
    }
}
