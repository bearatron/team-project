package use_case.remove_menu_item;

import entities.FoodTruck;
import use_case.SaveFailure;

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
            presenter.prepareFailView("Please choose the item to remove.");
        } else if (truck == null) {
            presenter.prepareFailView("You must be an owner with a registered truck.");
        } else if (!truck.hasMenuItem(name)) {
            presenter.prepareFailView("\"" + name + "\" is not on your menu.");
        } else {
            truck.removeMenuItem(name);
            try {
                dataAccessObject.save(truck);
            } catch (RuntimeException exception) {
                presenter.prepareFailView(SaveFailure.MESSAGE);
                return;
            }
            presenter.prepareSuccessView(new RemoveMenuItemOutputData(name));
        }
    }
}