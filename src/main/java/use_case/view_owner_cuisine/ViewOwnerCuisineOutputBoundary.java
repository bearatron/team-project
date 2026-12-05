package use_case.view_owner_cuisine;

/**
 * The output boundary for the View Owner Cuisine Use Case.
 */
public interface ViewOwnerCuisineOutputBoundary {

    /**
     * Prepares the success view for the View Owner Cuisine Use Case.
     *
     * @param outputData the truck's current cuisines and price range
     */
    void prepareSuccessView(ViewOwnerCuisineOutputData outputData);

    /**
     * Prepares the failure view for the View Owner Cuisine Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}

