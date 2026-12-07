package use_case.list_trucks;

import java.util.List;

/**
 * Output Data for the List Trucks Use Case.
 */
public class ListTrucksOutputData {
    private final List<TruckSummary> trucks;

    /**
     * Creates the output data. Copies the list so later changes to it do not leak in.
     *
     * @param trucks the trucks to list, sorted by name; empty if there are none
     */
    public ListTrucksOutputData(List<TruckSummary> trucks) {
        this.trucks = List.copyOf(trucks);
    }

    /**
     * Returns the trucks to list.
     *
     * @return an unmodifiable list of trucks, sorted by name
     */
    public List<TruckSummary> getTrucks() {
        return trucks;
    }
}
