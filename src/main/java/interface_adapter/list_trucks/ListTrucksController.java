package interface_adapter.list_trucks;

import use_case.list_trucks.ListTrucksInputBoundary;

/**
 * The Controller for the List Trucks Use Case.
 */
public class ListTrucksController {

    private final ListTrucksInputBoundary listTrucksInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param listTrucksInteractor the use case to call
     */
    public ListTrucksController(ListTrucksInputBoundary listTrucksInteractor) {
        this.listTrucksInteractor = listTrucksInteractor;
    }

    /**
     * Executes the List Trucks Use Case, which loads the truck list.
     */
    public void execute() {
        listTrucksInteractor.execute();
    }
}
