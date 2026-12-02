package use_case.remove_menu_item;

/**
 * The output boundary for the Remove Menu Item Use Case.
 */
public interface RemoveMenuItemOutputBoundary {

    /**
     * Prepares the success view for the Remove Menu Item Use Case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(RemoveMenuItemOutputData outputData);

    /**
     * Prepares the failure view for the Remove Menu Item Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
