package use_case.view_owner_location;

/**
 * The output boundary for the View Owner Location Use Case.
 */
public interface ViewOwnerLocationOutputBoundary {

    /**
     * Prepares the success view for the View Owner Location Use Case.
     *
     * @param outputData the owner's truck and its saved location
     */
    void prepareSuccessView(ViewOwnerLocationOutputData outputData);

    /**
     * Prepares the failure view for the View Owner Location Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
