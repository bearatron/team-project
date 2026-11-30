package use_case.map;

/**
 * Output Boundary for the Map Use Case.
 */
public interface MapOutputBoundary {
    /**
     * Prepares the success view for the Map Use Case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(MapOutputData outputData);

    /**
     * Prepares the failure view for the Map Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
