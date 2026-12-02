package use_case.view_owner_menu;

/**
 * The output boundary for the View Owner Menu Use Case.
 */
public interface ViewOwnerMenuOutputBoundary {

    /**
     * Prepares the success view for the View Owner Menu Use Case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(ViewOwnerMenuOutputData outputData);

    /**
     * Prepares the failure view for the View Owner Menu Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
