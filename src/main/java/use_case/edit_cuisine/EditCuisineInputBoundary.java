package use_case.edit_cuisine;

/**
 * The Input Boundary for the Edit Cuisine Use Case.
 */
public interface EditCuisineInputBoundary {

    /**
     * Executes the Edit Cuisine use case.
     *
     * @param editCuisineInputData the input data
     */
    void execute(EditCuisineInputData editCuisineInputData);
}
