package view;

import entities.Location;
import interface_adapter.edit_truck.EditTruckState;
import interface_adapter.edit_truck.EditTruckViewModel;
import interface_adapter.edit_truck.EditTruckViewModelListener;

import java.awt.*;
import javax.swing.*;

/**
 * The view where an owner edits their truck's details.
 */
public class EditTruckView extends JPanel implements EditTruckViewModelListener {
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);

    private final EditTruckViewModel viewModel;

    private final JLabel truckNameLabel = new JLabel(" ");
    private final JLabel coordinatesLabel = new JLabel(" ");
    private final JLabel messageLabel = new JLabel(" ");
    private final JButton saveButton = new JButton("Save location");
    private final JButton revertButton = new JButton("Revert");

    // TODO: add field and setter for UpdateTruckLocationController

    /**
     * Creates the Edit Truck view and registers it as a listener on its view model.
     *
     * @param viewModel the Edit Truck view model
     */
    public EditTruckView(EditTruckViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        final JLabel title = new JLabel("Edit my truck");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        final JLabel instructions = new JLabel(
                "To change your location, click anywhere on the map.");

        saveButton.addActionListener(event -> onSaveClicked());
        revertButton.addActionListener(event -> onRevertClicked());
        saveButton.setEnabled(false);
        revertButton.setEnabled(false);

        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(saveButton);
        buttons.add(revertButton);

        for (JComponent c : new JComponent[] {title, truckNameLabel, instructions,
                coordinatesLabel, buttons, messageLabel}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(title);
        add(truckNameLabel);
        add(instructions);
        add(coordinatesLabel);
        add(buttons);
        add(messageLabel);
    }

    private void onSaveClicked() {
        // TODO: call the UpdateTruckLocationController with the truck id and pending location
        System.out.println("Save clicked");
    }

    private void onRevertClicked() {
        final EditTruckState state = viewModel.getState();
        state.revertLocation();
        state.setMessage(null);
        state.setError(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void editTruckStateChanged() {
        final EditTruckState state = viewModel.getState();
        if (!state.isEditing()) {
            return;
        }

        truckNameLabel.setText(state.getTruckName());
        final Location pending = state.getPendingLocation();
        coordinatesLabel.setText(String.format("Location: %.5f, %.5f",
                pending.getLatitude(), pending.getLongitude()));

        final boolean changed = state.hasUnsavedChange();
        saveButton.setEnabled(changed);
        revertButton.setEnabled(changed);

        if (state.getError() != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getError());
        } else if (state.getMessage() != null) {
            messageLabel.setForeground(SUCCESS_GREEN);
            messageLabel.setText(state.getMessage());
        } else {
            messageLabel.setText(" ");
        }
    }
}
