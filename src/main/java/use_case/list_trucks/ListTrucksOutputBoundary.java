package use_case.list_trucks;

/**
 * The Output Boundary for the List Trucks Use Case.
 */
public interface ListTrucksOutputBoundary {

    /**
     * Prepares the success view for the List Trucks Use Case.
     *
     * @param outputData the trucks to list
     */
    void prepareSuccessView(ListTrucksOutputData outputData);

    /**
     * Prepares the failure view for the List Trucks Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
