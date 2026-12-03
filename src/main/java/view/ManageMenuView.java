package view;

import entities.MenuItem;
import interface_adapter.edit_menu_item.EditMenuItemController;
import interface_adapter.manage_menu.ManageMenuState;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.manage_menu.ManageMenuViewModelListener;
import interface_adapter.manage_menu.MenuItemRow;
import interface_adapter.view_owner_menu.ViewOwnerMenuController;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.text.AbstractDocument;

/**
 * The View that shows an owner their menu and lets them edit an item:
 * the menu list is on top, and selecting an item fills the edit form below.
 */
public class ManageMenuView extends JPanel implements ManageMenuViewModelListener {
    private static final int FIELD_WIDTH = 20;
    private static final int PADDING = 16;
    private static final int GRID_GAP = 8;
    private static final int VISIBLE_ROWS = 6;
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);

    private final ManageMenuViewModel viewModel;
    private EditMenuItemController editController;
    private ViewOwnerMenuController viewOwnerMenuController;
    private String username = "";

    /** True while stateChanged is refreshing the widgets, so selection events are ignored. */
    private boolean refreshing;

    private final DefaultListModel<MenuItemRow> listModel = new DefaultListModel<>();
    private final JList<MenuItemRow> menuList = new JList<>(listModel);
    private final JLabel emptyMenuLabel = new JLabel("No items on your menu yet.");
    private final JTextField nameField = new JTextField(FIELD_WIDTH);
    private final JTextField priceField = new JTextField(FIELD_WIDTH);
    private final JTextField descriptionField = new JTextField(FIELD_WIDTH);
    private final JButton saveButton = new JButton("Save changes");
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the Manage Menu view.
     *
     * @param viewModel the Manage Menu view model
     */
    public ManageMenuView(ManageMenuViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuList.setVisibleRowCount(VISIBLE_ROWS);
        menuList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                onItemSelected();
            }
        });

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

        saveButton.addActionListener(event -> onSaveClicked());
        saveButton.setEnabled(false);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(centeredRow(new JLabel("Your menu (select an item to edit it)")));
        add(centeredRow(new JScrollPane(menuList)));
        add(centeredRow(emptyMenuLabel));
        add(centeredRow(form));
        add(centeredRow(saveButton));
        add(centeredRow(messageLabel));
    }

    /**
     * Loads the owner's menu into the list by running the View Owner Menu use case.
     */
    public void loadMenu() {
        if (viewOwnerMenuController != null) {
            viewOwnerMenuController.execute(username);
        }
    }

    /**
     * Fills the edit form with the item the owner selected in the list.
     */
    private void onItemSelected() {
        final MenuItemRow row = menuList.getSelectedValue();
        if (!refreshing && row != null) {
            viewModel.getState().selectItem(row);
            viewModel.notifyStateChanged();
        }
    }

    /**
     * Saves what the user typed into the state, then runs the Edit Menu Item use case.
     */
    private void onSaveClicked() {
        if (editController != null) {
            final ManageMenuState current = viewModel.getState();
            current.setName(nameField.getText());
            current.setPrice(priceField.getText());
            current.setDescription(descriptionField.getText());

            editController.execute(username, current.getSelectedName(),
                    nameField.getText(), priceField.getText(), descriptionField.getText());
        }
    }

    /**
     * Sets the controller this view sends edits to.
     *
     * @param editController the Edit Menu Item controller
     */
    public void setEditController(EditMenuItemController editController) {
        this.editController = editController;
    }

    /**
     * Sets the controller this view uses to load the owner's menu.
     *
     * @param viewOwnerMenuController the View Owner Menu controller
     */
    public void setViewOwnerMenuController(ViewOwnerMenuController viewOwnerMenuController) {
        this.viewOwnerMenuController = viewOwnerMenuController;
    }

    /**
     * Sets the logged-in user whose menu is shown and edited.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public void stateChanged() {
        final ManageMenuState state = viewModel.getState();
        refreshing = true;

        listModel.clear();
        listModel.addAll(state.getItems());
        menuList.clearSelection();
        for (int i = 0; i < listModel.size(); i++) {
            if (listModel.get(i).name().equals(state.getSelectedName())) {
                menuList.setSelectedIndex(i);
            }
        }
        emptyMenuLabel.setVisible(listModel.isEmpty());

        nameField.setText(state.getName());
        priceField.setText(state.getPrice());
        descriptionField.setText(state.getDescription());
        saveButton.setEnabled(state.getSelectedName() != null);

        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        } else if (state.getSuccessMessage() != null) {
            messageLabel.setForeground(SUCCESS_GREEN);
            messageLabel.setText(state.getSuccessMessage());
        } else {
            messageLabel.setText(" ");
        }

        refreshing = false;
    }

    private static JPanel centeredRow(JComponent component) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row.add(component);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }
}
