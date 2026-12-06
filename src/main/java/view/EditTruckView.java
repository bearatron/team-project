package view;

import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewModelListener;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.manage_menu.MenuItemRow;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;

/**
 * The owner's Edit my truck screen: the Edit Details section on top and the
 * Edit Menu section below. Each section keeps its own view model and
 * controllers; this view only lays them out, reloads them whenever the screen
 * is shown, and keeps the price range in the Edit Details section up to date
 * when the menu changes.
 */
public class EditTruckView extends JPanel implements DetailsViewModelListener {

    /** The name this view is registered under in the details pane. */
    public static final String VIEW_NAME = "edit my truck";

    private static final int PADDING = 16;
    private static final float TITLE_FONT_SIZE = 18f;

    private final CuisineFormView cuisineFormView;
    private final ManageMenuView manageMenuView;
    private final ManageMenuViewModel manageMenuViewModel;
    private final DetailsViewModel detailsViewModel;
    private Runnable onDone;

    /** The menu rows last seen, so the price range is only reloaded when they change. */
    private List<MenuItemRow> lastMenuItems;

    /**
     * Creates the Edit my truck screen from its two sections.
     *
     * @param cuisineFormView the Edit Details section
     * @param manageMenuView the Edit Menu section
     * @param manageMenuViewModel the menu section's view model, watched for menu changes
     * @param detailsViewModel the details pane's view model, watched so this screen
     *     reloads each time it is shown
     */
    public EditTruckView(CuisineFormView cuisineFormView, ManageMenuView manageMenuView,
                         ManageMenuViewModel manageMenuViewModel,
                         DetailsViewModel detailsViewModel) {
        this.cuisineFormView = cuisineFormView;
        this.manageMenuView = manageMenuView;
        this.manageMenuViewModel = manageMenuViewModel;
        this.manageMenuViewModel.addListener(this::onMenuStateChanged);
        this.detailsViewModel = detailsViewModel;
        this.detailsViewModel.addListener(this);

        final JButton doneButton = new JButton("Done");
        doneButton.addActionListener(event -> onDoneClicked());

        final JLabel title = new JLabel("Edit my truck");
        title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));

        final JLabel menuTitle = new JLabel("Edit Menu");
        menuTitle.setFont(menuTitle.getFont().deriveFont(Font.BOLD));

        final JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(PADDING, 0, PADDING, 0));
        content.add(FormRows.centeredRow(title));
        content.add(FormRows.centeredRow(doneButton));
        content.add(cuisineFormView);
        content.add(new JSeparator());
        content.add(FormRows.centeredRow(menuTitle));
        content.add(manageMenuView);

        setLayout(new BorderLayout());
        add(new JScrollPane(content), BorderLayout.CENTER);
    }

    /**
     * Loads both sections: the owner's cuisines and price range, and their menu.
     * Call this each time the screen is shown, so it shows the latest data.
     */
    public void loadTruck() {
        cuisineFormView.loadDetails();
        manageMenuView.loadMenu();
    }

    /**
     * Sets what happens when the owner presses Done, for example going back to
     * the screen they came from.
     *
     * @param onDone the action to run
     */
    public void setOnDone(Runnable onDone) {
        this.onDone = onDone;
    }

    /**
     * Runs the Done action, if one was set.
     */
    private void onDoneClicked() {
        if (onDone != null) {
            onDone.run();
        }
    }

    /**
     * Reloads both sections when the details pane switches to this screen, so
     * the owner always sees their latest cuisines, price range and menu.
     */
    @Override
    public void stateChanged() {
        if (VIEW_NAME.equals(detailsViewModel.getState().getCurrentViewName())) {
            loadTruck();
        }
    }

    /**
     * Reloads the Edit Details section when the menu's items change, since the
     * price range is calculated from the menu. Selecting an item does not
     * change the items, so it does not reload anything.
     */
    private void onMenuStateChanged() {
        final List<MenuItemRow> items = manageMenuViewModel.getState().getItems();
        if (!items.equals(lastMenuItems)) {
            lastMenuItems = items;
            cuisineFormView.loadDetails();
        }
    }
}