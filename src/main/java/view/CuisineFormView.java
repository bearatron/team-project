package view;

import interface_adapter.cuisine_form.CuisineFormState;
import interface_adapter.cuisine_form.CuisineFormViewModel;
import interface_adapter.cuisine_form.CuisineFormViewModelListener;
import interface_adapter.edit_cuisine.EditCuisineController;
import interface_adapter.view_owner_cuisine.ViewOwnerCuisineController;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The Edit Details section of the owner's Edit my truck screen: the truck's
 * cuisines, which the owner can change, and its price range, which is
 * calculated from the menu and shown read-only.
 */
public class CuisineFormView extends JPanel implements CuisineFormViewModelListener {
    private static final int FIELD_WIDTH = 12;
    private static final int PADDING = 16;
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);

    private final CuisineFormViewModel viewModel;
    private EditCuisineController editCuisineController;
    private ViewOwnerCuisineController viewOwnerCuisineController;
    private String username = "";

    private final JTextField cuisineField = new JTextField(FIELD_WIDTH);
    private final JLabel priceRangeLabel = new JLabel(" ");
    private final JButton changeLocationButton = new JButton("Change location");
    private final JButton saveButton = new JButton("Save details");
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the Edit Details section.
     *
     * @param viewModel the Cuisine Form view model
     */
    public CuisineFormView(CuisineFormViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        final JLabel title = new JLabel("Edit Details");
        title.setFont(title.getFont().deriveFont(Font.BOLD));

        final JPanel form = new JPanel(new GridBagLayout());
        FormRows.addFormRow(form, 0, "Cuisines:", cuisineField);
        FormRows.addFormRow(form, 1, "Price range:", priceRangeLabel);

        // Placeholder until the Update Location use case is connected here.
        changeLocationButton.setEnabled(false);
        changeLocationButton.setToolTipText("Changing your location is coming soon.");

        saveButton.addActionListener(event -> onSaveClicked());
        cuisineField.addActionListener(event -> onSaveClicked());

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(FormRows.centeredRow(title));
        add(FormRows.stretchedRow(form));
        add(FormRows.centeredRow(new JLabel("Separate cuisines with commas.")));
        add(FormRows.centeredRow(new JLabel("The price range is based on your menu.")));
        add(FormRows.centeredRow(changeLocationButton, saveButton));
        add(FormRows.centeredRow(messageLabel));
    }

    /**
     * Loads the owner's current cuisines and price range into the form by
     * running the View Owner Cuisine use case.
     */
    public void loadDetails() {
        if (viewOwnerCuisineController != null) {
            viewOwnerCuisineController.execute(username);
        }
    }

    /**
     * Saves what the user typed into the state, then runs the Edit Cuisine use case.
     */
    private void onSaveClicked() {
        if (editCuisineController != null) {
            viewModel.getState().setCuisineText(cuisineField.getText());
            editCuisineController.execute(username, cuisineField.getText());
        }
    }

    /**
     * Sets the controller this view sends cuisine edits to.
     *
     * @param editCuisineController the Edit Cuisine controller
     */
    public void setEditCuisineController(EditCuisineController editCuisineController) {
        this.editCuisineController = editCuisineController;
    }

    /**
     * Sets the controller this view uses to load the owner's current details.
     *
     * @param viewOwnerCuisineController the View Owner Cuisine controller
     */
    public void setViewOwnerCuisineController(
            ViewOwnerCuisineController viewOwnerCuisineController) {
        this.viewOwnerCuisineController = viewOwnerCuisineController;
    }

    /**
     * Sets the logged-in user whose truck details are shown and edited.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public void stateChanged() {
        final CuisineFormState state = viewModel.getState();
        cuisineField.setText(state.getCuisineText());
        priceRangeLabel.setText(state.getPriceRangeText());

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
