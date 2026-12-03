package view;

import entities.MenuItem;
import interface_adapter.remove_menu_item.RemoveMenuItemController;
import interface_adapter.remove_menu_item.RemoveMenuItemState;
import interface_adapter.remove_menu_item.RemoveMenuItemViewModel;
import interface_adapter.remove_menu_item.RemoveMenuItemViewModelListener;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;

/**
 * The View that lets an owner remove an item from their food truck's menu.
 */
public class RemoveMenuItemView extends JPanel implements RemoveMenuItemViewModelListener {
    private static final int FIELD_WIDTH = 12;
    private static final int PADDING = 16;
    private static final int GRID_GAP = 8;
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);

    private final RemoveMenuItemViewModel viewModel;
    private RemoveMenuItemController controller;
    private String username = "";

    private final JTextField nameField = new JTextField(FIELD_WIDTH);
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the Remove Menu Item view.
     *
     * @param viewModel the Remove Menu Item view model
     */
    public RemoveMenuItemView(RemoveMenuItemViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        ((AbstractDocument) nameField.getDocument())
                .setDocumentFilter(new MaxLengthDocumentFilter(MenuItem.MAX_NAME_LENGTH));

        final JPanel form = new JPanel(new GridBagLayout());
        addFormRow(form, 0, "Item name:", nameField);

        final JButton removeButton = new JButton("Remove item");
        removeButton.addActionListener(event -> onRemoveClicked());

        final JLabel title = new JLabel("Remove a menu item");

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(centeredRow(title));
        add(stretchedRow(form));
        add(centeredRow(removeButton));
        add(centeredRow(messageLabel));
    }

    /**
     * Saves what the user typed into the state, then runs the use case.
     */
    private void onRemoveClicked() {
        if (controller != null) {
            final RemoveMenuItemState current = viewModel.getState();
            current.setName(nameField.getText());

            controller.execute(username, nameField.getText());
        }
    }

    /**
     * Sets the controller this view sends user actions to.
     *
     * @param controller the Remove Menu Item controller
     */
    public void setController(RemoveMenuItemController controller) {
        this.controller = controller;
    }

    /**
     * Sets the logged-in user whose truck items are removed from.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public void stateChanged() {
        final RemoveMenuItemState state = viewModel.getState();
        nameField.setText(state.getName());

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

    /**
     * Adds one label and its text field to the form. The label keeps its full
     * width, and the field takes up the rest of the row, so the form fits the
     * narrow details pane without cutting off any text.
     *
     * @param form the form panel, which uses a GridBagLayout
     * @param row the row index
     * @param labelText the text of the label
     * @param field the text field
     */
    private static void addFormRow(JPanel form, int row, String labelText, JTextField field) {
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.LINE_END;
        labelConstraints.insets = new Insets(GRID_GAP / 2, 0, GRID_GAP / 2, GRID_GAP);
        form.add(new JLabel(labelText), labelConstraints);

        final GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(GRID_GAP / 2, 0, GRID_GAP / 2, 0);
        form.add(field, fieldConstraints);
    }

    /**
     * Wraps a component in a row that stretches to the panel's full width but
     * keeps its own height, so BoxLayout does not stretch it vertically.
     *
     * @param component the component to wrap
     * @return the row panel
     */
    private static JPanel stretchedRow(JComponent component) {
        final JPanel row = new JPanel(new BorderLayout());
        row.add(component, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static JPanel centeredRow(JComponent component) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row.add(component);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }
}
