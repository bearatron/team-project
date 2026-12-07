package use_case.list_trucks;

import entities.FoodTruck;

import java.util.List;

/**
 * DAO interface for the List Trucks Use Case.
 */
public interface ListTrucksDataAccessInterface {

    /**
     * Returns every food truck.
     *
     * @return all trucks; empty if there are none
     */
    List<FoodTruck> getAllTrucks();
}
