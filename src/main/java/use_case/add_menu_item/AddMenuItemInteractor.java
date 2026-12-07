package use_case.add_menu_item;

import entities.FoodTruck;
import entities.MenuItem;
import use_case.MenuItemInputValidator;
import use_case.SaveFailure;

import java.math.BigDecimal;

/**
 * The interactor for the Add Menu Item use case.
 */
public class AddMenuItemInteractor implements AddMenuItemInputBoundary {
    private final AddMenuItemDataAccessInterface dataAccess;
    private final AddMenuItemOutputBoundary presenter;

    /**
     * Creates a new AddMenuItemInteractor.
     *
     * @param dataAccess the data access object
     * @param presenter the output boundary
     */
    public AddMenuItemInteractor(AddMenuItemDataAccessInterface dataAccess,
                                 AddMenuItemOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(AddMenuItemInputData inputData) {
        // 1. Find the owner's truck
        final FoodTruck truck = dataAccess.getTruckByOwner(inputData.getUsername());
        if (truck == null) {
            presenter.prepareFailView("You must be an owner with a registered truck.");
            return;
        }

        // 2. Clean and validate the fields
        final String name = MenuItemInputValidator.cleanName(inputData.getName());
        final String description =
                MenuItemInputValidator.cleanDescription(inputData.getDescription());
        final BigDecimal price = MenuItemInputValidator.parsePrice(inputData.getPrice());
        final String error = MenuItemInputValidator.findError(name, price, description);
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }

        // 3. Check for a duplicate name
        if (truck.hasMenuItem(name)) {
            presenter.prepareFailView("An item named \"" + name + "\" already exists.");
            return;
        }

        // 4. Add the item, save, and report success
        truck.addMenuItem(new MenuItem(name, description, price));
        try {
            dataAccess.save(truck);
        } catch (RuntimeException exception) {
            presenter.prepareFailView(SaveFailure.MESSAGE);
            return;
        }

        presenter.prepareSuccessView(new AddMenuItemOutputData(name, description, price));
    }
}
