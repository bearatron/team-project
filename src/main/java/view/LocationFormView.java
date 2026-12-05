package view;

import interface_adapter.truck_location.TruckLocationState;
import interface_adapter.truck_location.TruckLocationViewModel;
import interface_adapter.truck_location.TruckLocationViewModelListener;
import interface_adapter.update_truck_location.UpdateTruckLocationController;
import interface_adapter.view_owner_location.ViewOwnerLocationController;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The Edit Location section of the owner's Edit my truck screen. While it is
 * loaded, clicking the map moves the owner's pin; the owner then saves the new
 * location or reverts to the saved one.
 */
public class LocationFormView extends JPanel implements TruckLocationViewModelListener {
    private static final int PADDING = 16;
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);
    private static final String COORDINATE_FORMAT = "%.5f, %.5f";

    private final TruckLocationViewModel viewModel;
    private ViewOwnerLocationController viewOwnerLocationController;
    private UpdateTruckLocationController updateTruckLocationController;
    private String username = "";

    private final JLabel coordinatesLabel = new JLabel(" ");
    private final JButton revertButton = new JButton("Revert");
    private final JButton saveButton = new JButton("Save location");
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the Edit Location section.
     *
     * @param viewModel the Truck Location view model
     */
    public LocationFormView(TruckLocationViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        final JLabel title = new JLabel("Edit Location");
        title.setFont(title.getFont().deriveFont(Font.BOLD));

        final JPanel form = new JPanel(new GridBagLayout());
        FormRows.addFormRow(form, 0, "Location:", coordinatesLabel);

        revertButton.addActionListener(event -> onRevertClicked());
        saveButton.addActionListener(event -> onSaveClicked());
        revertButton.setEnabled(false);
        saveButton.setEnabled(false);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(FormRows.centeredRow(title));
        add(FormRows.stretchedRow(form));
        add(FormRows.centeredRow(new JLabel("Click anywhere on the map to move your truck.")));
        add(FormRows.centeredRow(revertButton, saveButton));
        add(FormRows.centeredRow(messageLabel));
    }

    /**
     * Loads the owner's saved location by running the View Owner Location use
     * case, which also selects their truck on the map and starts editing.
     */
    public void loadLocation() {
        if (viewOwnerLocationController != null) {
            viewOwnerLocationController.execute(username);
        }
    }

    /**
     * Stops editing and discards any unsaved move. Call this when the owner
     * leaves the Edit my truck screen, so map clicks select trucks again.
     */
    public void stopEditing() {
        viewModel.getState().stopEditing();
        viewModel.notifyStateChanged();
    }

    /**
     * Saves the pin's current position by running the Update Truck Location use case.
     */
    private void onSaveClicked() {
        if (updateTruckLocationController != null) {
            final TruckLocationState state = viewModel.getState();
            updateTruckLocationController.execute(username,
                    state.getPendingLatitude(), state.getPendingLongitude());
        }
    }

    /**
     * Moves the pin back to the saved location. Nothing is saved, so no use case runs.
     */
    private void onRevertClicked() {
        viewModel.getState().revert();
        viewModel.notifyStateChanged();
    }

    /**
     * Sets the controller this view uses to load the owner's saved location.
     *
     * @param viewOwnerLocationController the View Owner Location controller
     */
    public void setViewOwnerLocationController(
            ViewOwnerLocationController viewOwnerLocationController) {
        this.viewOwnerLocationController = viewOwnerLocationController;
    }

    /**
     * Sets the controller this view sends new locations to.
     *
     * @param updateTruckLocationController the Update Truck Location controller
     */
    public void setUpdateTruckLocationController(
            UpdateTruckLocationController updateTruckLocationController) {
        this.updateTruckLocationController = updateTruckLocationController;
    }

    /**
     * Sets the logged-in user whose truck is moved.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public void stateChanged() {
        final TruckLocationState state = viewModel.getState();

        if (state.isEditing()) {
            String coordinates = String.format(COORDINATE_FORMAT,
                    state.getPendingLatitude(), state.getPendingLongitude());
            if (state.hasUnsavedChange()) {
                coordinates += " (unsaved)";
            }
            coordinatesLabel.setText(coordinates);
        } else {
            coordinatesLabel.setText(" ");
        }

        revertButton.setEnabled(state.hasUnsavedChange());
        saveButton.setEnabled(state.hasUnsavedChange());

        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        } else if (state.getSuccessMessage() != null) {
            messageLabel.setForeground(SUCCESS_GREEN);
            messageLabel.setText(state.getSuccessMessage());
        } else {
            messageLabel.setText(" ");
        }
    }
}
