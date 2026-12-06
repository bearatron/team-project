package use_case.edit_cuisine;

/**
 * The output boundary for the Edit Cuisine Use Case.
 */
public interface EditCuisineOutputBoundary {

    /**
     * Prepares the success view for the Edit Cuisine Use Case.
     *
     * @param outputData the truck's cuisines and price range after the edit
     */
    void prepareSuccessView(EditCuisineOutputData outputData);

    /**
     * Prepares the failure view for the Edit Cuisine Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
