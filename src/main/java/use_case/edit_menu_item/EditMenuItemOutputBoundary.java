package use_case.edit_menu_item;

/**
 * The output boundary for the Edit Menu Item Use Case.
 */
public interface EditMenuItemOutputBoundary {

    /**
     * Prepares the success view for the Edit Menu Item Use Case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(EditMenuItemOutputData outputData);

    /**
     * Prepares the failure view for the Edit Menu Item Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}