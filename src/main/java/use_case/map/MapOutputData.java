package use_case.map;

import java.util.List;

/**
 * Output Data for the Map Use Case.
 */
public class MapOutputData {
    private final List<TruckMapInfo> trucks;

    /**
     * Creates output data holding the trucks to show on the map.
     * Makes a copy to prevent the presenter from modifying the list
     * It also prevents unintentional changes from leaking in
     * if the DAO modifies it afterward.
     *
     * @param trucks the trucks; empty if there are none
     */
    public MapOutputData(List<TruckMapInfo> trucks) {
        this.trucks = List.copyOf(trucks);
    }

    /**
     * Returns the trucks to show on the map.
     *
     * @return an unmodifiable list of trucks
     */
    public List<TruckMapInfo> getTrucks() {
        return trucks;
    }
}
