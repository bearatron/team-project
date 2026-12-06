package use_case.edit_menu_item;

import entities.FoodTruck;
import entities.MenuItem;
import use_case.MenuItemInputValidator;
import use_case.SaveFailure;

import java.math.BigDecimal;

/**
 * The Edit Menu Item Interactor.
 */
public class EditMenuItemInteractor implements EditMenuItemInputBoundary {
    private final EditMenuItemDataAccessInterface dataAccessObject;
    private final EditMenuItemOutputBoundary presenter;

    /**
     * Creates a new interactor for the Edit Menu Item Use Case.
     *
     * @param dataAccessObject the data access object for food trucks
     * @param presenter the output boundary to send results to
     */
    public EditMenuItemInteractor(EditMenuItemDataAccessInterface dataAccessObject,
                                  EditMenuItemOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(EditMenuItemInputData editMenuItemInputData) {
        final String originalName =
                MenuItemInputValidator.cleanName(editMenuItemInputData.getOriginalName());
        final FoodTruck truck =
                dataAccessObject.getTruckByOwner(editMenuItemInputData.getUsername());
        MenuItem item = null;
        if (truck != null) {
            item = truck.getMenuItem(originalName);
        }

        final String newName =
                MenuItemInputValidator.cleanName(editMenuItemInputData.getNewName());
        final String description =
                MenuItemInputValidator.cleanDescription(editMenuItemInputData.getDescription());
        final BigDecimal price =
                MenuItemInputValidator.parsePrice(editMenuItemInputData.getPrice());
        final String error = MenuItemInputValidator.findError(newName, price, description);

        if (originalName.isEmpty()) {
            presenter.prepareFailView("Please choose the item to edit.");
        } else if (truck == null) {
            presenter.prepareFailView("You must be an owner with a registered truck.");
        } else if (item == null) {
            presenter.prepareFailView("\"" + originalName + "\" is not on your menu.");
        } else if (error != null) {
            presenter.prepareFailView(error);
        } else if (isNameTakenByAnotherItem(truck, item, newName)) {
            presenter.prepareFailView("An item named \"" + newName + "\" already exists.");
        } else {
            truck.updateMenuItem(item.getName(), new MenuItem(newName, description, price));
            try {
                dataAccessObject.save(truck);
            } catch (RuntimeException exception) {
                presenter.prepareFailView(SaveFailure.MESSAGE);
                return;
            }
            presenter.prepareSuccessView(
                    new EditMenuItemOutputData(item.getName(), newName, description, price));
        }
    }

    /**
     * Returns whether a menu item other than the one being edited already uses
     * the new name. Names are compared case-insensitively, so changing only
     * the capitalization of an item's own name is allowed.
     *
     * @param truck the owner's truck
     * @param item the item being edited
     * @param newName the name the owner wants to give the item
     * @return true if a different item already has that name
     */
    private boolean isNameTakenByAnotherItem(FoodTruck truck, MenuItem item, String newName) {
        return !newName.equalsIgnoreCase(item.getName()) && truck.hasMenuItem(newName);
    }
}