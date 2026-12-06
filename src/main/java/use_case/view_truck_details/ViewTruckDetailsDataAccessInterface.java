package use_case.view_truck_details;

import entities.FoodTruck;

/**
 * DAO interface for the View Truck Details Use Case.
 */
public interface ViewTruckDetailsDataAccessInterface {

    /**
     * Returns the truck with the given name.
     *
     * @param name the truck's name
     * @return the truck, or {@code null} if no truck has that name
     */
    FoodTruck getTruck(String name);
}
