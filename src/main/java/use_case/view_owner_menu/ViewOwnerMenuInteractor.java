package use_case.view_owner_menu;

import entities.FoodTruck;

import java.util.List;

/**
 * The View Owner Menu Interactor.
 */
public class ViewOwnerMenuInteractor implements ViewOwnerMenuInputBoundary {
    private final ViewOwnerMenuDataAccessInterface dataAccessObject;
    private final ViewOwnerMenuOutputBoundary presenter;

    /**
     * Creates a new interactor for the View Owner Menu Use Case.
     *
     * @param dataAccessObject the data access object for food trucks
     * @param presenter the output boundary to send results to
     */
    public ViewOwnerMenuInteractor(ViewOwnerMenuDataAccessInterface dataAccessObject,
                                   ViewOwnerMenuOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewOwnerMenuInputData viewOwnerMenuInputData) {
        final FoodTruck truck =
                dataAccessObject.getTruckByOwner(viewOwnerMenuInputData.getUsername());

        if (truck == null) {
            presenter.prepareFailView("You must be an owner with a registered truck.");
        } else {
            final List<MenuItemInfo> items = truck.getMenu().stream()
                    .map(item -> new MenuItemInfo(
                            item.getName(), item.getDescription(), item.getPrice()))
                    .toList();
            presenter.prepareSuccessView(new ViewOwnerMenuOutputData(items));
        }
    }
}
