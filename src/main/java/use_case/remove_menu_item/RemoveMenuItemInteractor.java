package use_case.remove_menu_item;

import entities.FoodTruck;

/**
 * The Remove Menu Item Interactor.
 */
public class RemoveMenuItemInteractor implements RemoveMenuItemInputBoundary {
    private final RemoveMenuItemDataAccessInterface dataAccessObject;
    private final RemoveMenuItemOutputBoundary presenter;

    /**
     * Creates a new interactor for the Remove Menu Item Use Case.
     *
     * @param dataAccessObject the data access object for food trucks
     * @param presenter the output boundary to send results to
     */
    public RemoveMenuItemInteractor(RemoveMenuItemDataAccessInterface dataAccessObject,
                                    RemoveMenuItemOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(RemoveMenuItemInputData removeMenuItemInputData) {
        final String username = removeMenuItemInputData.getUsername();
        final String name = removeMenuItemInputData.getName() == null
                ? "" : removeMenuItemInputData.getName().trim();
        final FoodTruck truck = dataAccessObject.getTruckByOwner(username);

        if (name.isEmpty()) {
            presenter.prepareFailView("Please enter the name of the item to remove.");
        } else if (truck == null) {
            presenter.prepareFailView("You don't have a food truck to remove items from.");
        } else if (!truck.hasMenuItem(name)) {
            presenter.prepareFailView("\"" + name + "\" is not on your menu.");
        } else {
            truck.removeMenuItem(name);
            dataAccessObject.save(truck);
            presenter.prepareSuccessView(new RemoveMenuItemOutputData(name));
        }
    }
}
