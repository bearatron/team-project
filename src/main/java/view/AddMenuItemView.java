package view;

import entities.MenuItem;
import interface_adapter.add_menu_item.AddMenuItemController;
import interface_adapter.add_menu_item.AddMenuItemState;
import interface_adapter.add_menu_item.AddMenuItemViewModel;
import interface_adapter.add_menu_item.AddMenuItemViewModelListener;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;

/**
 * The view for adding a menu item to a food truck.
 */
public class AddMenuItemView extends JPanel implements AddMenuItemViewModelListener {
    private static final int FIELD_WIDTH = 20;
    private static final int PADDING = 16;
    private static final int GRID_GAP = 8;
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);

    private final AddMenuItemViewModel viewModel;
    private AddMenuItemController controller;
    private String username = "";

    private final JTextField nameField = new JTextField(FIELD_WIDTH);
    private final JTextField priceField = new JTextField(FIELD_WIDTH);
    private final JTextField descriptionField = new JTextField(FIELD_WIDTH);
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the Add Menu Item view.
     *
     * @param viewModel the Add Menu Item view model
     */
    public AddMenuItemView(AddMenuItemViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        ((AbstractDocument) priceField.getDocument())
                .setDocumentFilter(new PriceDocumentFilter());
        ((AbstractDocument) nameField.getDocument())
                .setDocumentFilter(new MaxLengthDocumentFilter(MenuItem.MAX_NAME_LENGTH));
        ((AbstractDocument) descriptionField.getDocument())
                .setDocumentFilter(new MaxLengthDocumentFilter(MenuItem.MAX_DESCRIPTION_LENGTH));

        final JPanel form = new JPanel(new GridLayout(0, 2, GRID_GAP, GRID_GAP));
        form.add(new JLabel("Item name:"));
        form.add(nameField);
        form.add(new JLabel("Price:"));
        form.add(priceField);
        form.add(new JLabel("Description (optional):"));
        form.add(descriptionField);

        JButton addButton = new JButton("Add item");
        addButton.addActionListener(event -> onAddClicked());

        final JLabel title = new JLabel("Add a menu item");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(title);
        add(form);
        add(addButton);
        add(messageLabel);
    }

    /**
     * Saves what the user typed into the state, then runs the use case.
     */
    private void onAddClicked() {
        if (controller != null) {
            final AddMenuItemState current = viewModel.getState();
            current.setName(nameField.getText());
            current.setPrice(priceField.getText());
            current.setDescription(descriptionField.getText());

            controller.execute(username, nameField.getText(),
                    priceField.getText(), descriptionField.getText());
        }
    }

    /**
     * Sets the controller this view sends user actions to.
     *
     * @param controller the Add Menu Item controller
     */
    public void setController(AddMenuItemController controller) {
        this.controller = controller;
    }

    /**
     * Sets the logged-in user whose truck items are added to.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public void stateChanged() {
        final AddMenuItemState state = viewModel.getState();
        nameField.setText(state.getName());
        priceField.setText(state.getPrice());
        descriptionField.setText(state.getDescription());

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