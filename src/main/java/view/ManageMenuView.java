package view;

import entities.MenuItem;
import interface_adapter.edit_menu_item.EditMenuItemController;
import interface_adapter.manage_menu.ManageMenuState;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.manage_menu.ManageMenuViewModelListener;
import interface_adapter.manage_menu.MenuItemRow;
import interface_adapter.remove_menu_item.RemoveMenuItemController;
import interface_adapter.view_owner_menu.ViewOwnerMenuController;

import java.awt.Color;
import java.awt.Dialog;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;

/**
 * The View that shows an owner their menu and lets them edit an item:
 * the menu list is on top, and selecting an item fills the edit form below.
 */
public class ManageMenuView extends JPanel implements ManageMenuViewModelListener {
    private static final int FIELD_WIDTH = 12;
    private static final int PADDING = 16;
    private static final int VISIBLE_ROWS = 6;
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);

    private final ManageMenuViewModel viewModel;
    private EditMenuItemController editController;
    private RemoveMenuItemController removeController;
    private AddMenuItemView addMenuItemView;
    private ViewOwnerMenuController viewOwnerMenuController;
    private String username = "";

    /** True while stateChanged is refreshing the widgets, so selection events are ignored. */
    private boolean refreshing;

    /** True once an item was added in the currently open Add item popup. */
    private boolean itemAdded;

    private final DefaultListModel<MenuItemRow> listModel = new DefaultListModel<>();
    private final JList<MenuItemRow> menuList = new JList<>(listModel);
    private final JLabel emptyMenuLabel = new JLabel("No items on your menu yet.");
    private final JButton addItemButton = new JButton("Add item");
    private final JTextField nameField = new JTextField(FIELD_WIDTH);
    private final JTextField priceField = new JTextField(FIELD_WIDTH);
    private final JTextField descriptionField = new JTextField(FIELD_WIDTH);
    private final JButton saveButton = new JButton("Save changes");
    private final JButton removeButton = new JButton("Remove item");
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

        final JPanel form = new JPanel(new GridBagLayout());
        FormRows.addFormRow(form, 0, "Item name:", nameField);
        FormRows.addFormRow(form, 1, "Price:", priceField);
        FormRows.addFormRow(form, 2, "Description (optional):", descriptionField);

        saveButton.addActionListener(event -> onSaveClicked());
        saveButton.setEnabled(false);
        removeButton.addActionListener(event -> onRemoveClicked());
        addItemButton.addActionListener(event -> onAddItemClicked());
        removeButton.setEnabled(false);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(FormRows.centeredRow(new JLabel("Your menu (select an item to edit it)")));
        add(FormRows.stretchedRow(new JScrollPane(menuList)));
        add(FormRows.centeredRow(emptyMenuLabel));
        add(FormRows.centeredRow(addItemButton));
        add(FormRows.stretchedRow(form));
        add(FormRows.centeredRow(removeButton, saveButton));
        add(FormRows.centeredRow(messageLabel));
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
     * Opens the Add Menu Item form in a popup. The popup is modal, so the rest
     * of the app is blocked until it closes. It closes when the owner presses
     * Cancel or an item is added; after an add, the menu is reloaded so the
     * new item appears in the list.
     */
    private void onAddItemClicked() {
        if (addMenuItemView != null) {
            final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                    "Add menu item", Dialog.ModalityType.APPLICATION_MODAL);
            itemAdded = false;
            addMenuItemView.setOnCancel(dialog::dispose);
            addMenuItemView.setOnItemAdded(() -> {
                itemAdded = true;
                dialog.dispose();
            });
            addMenuItemView.clearForm();

            dialog.add(addMenuItemView);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            // Waits here until the popup closes, because the popup is modal.
            dialog.setVisible(true);

            if (itemAdded) {
                loadMenu();
            }
        }
    }

    /**
     * Asks the owner to confirm, then runs the Remove Menu Item use case on the
     * selected item. Nothing happens if the owner chooses No or closes the dialog.
     */
    private void onRemoveClicked() {
        final String selectedName = viewModel.getState().getSelectedName();
        if (removeController != null && selectedName != null) {
            final int choice = JOptionPane.showConfirmDialog(this,
                    "Remove \"" + selectedName + "\" from your menu?",
                    "Remove item", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                removeController.execute(username, selectedName);
            }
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
     * Sets the Add Menu Item form shown in the Add item popup.
     *
     * @param addMenuItemView the Add Menu Item view
     */
    public void setAddMenuItemView(AddMenuItemView addMenuItemView) {
        this.addMenuItemView = addMenuItemView;
    }

    /**
     * Sets the controller this view sends removals to.
     *
     * @param removeController the Remove Menu Item controller
     */
    public void setRemoveController(RemoveMenuItemController removeController) {
        this.removeController = removeController;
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
        removeButton.setEnabled(state.getSelectedName() != null);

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
}
