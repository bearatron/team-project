package view;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.AuthenticationViewModelListener;
import interface_adapter.authentication.LogoutController;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewModelListener;
import view.components.PillActionButton;
import view.components.PillToggleButton;
import view.components.RefreshableCard;
import view.components.SegmentedNavigationPanel;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

/**
 * The right-hand details panel of the dual pane view.
 *
 * <p>It holds one card per view added with {@link #addView} and shows the
 * card whose name matches the current view name in the state of its
 * {@link DetailsViewModel}.
 */
public class DetailsView extends JPanel implements DetailsViewModelListener,
        AuthenticationViewModelListener {
    private final CardLayout cardLayout;
    private final JPanel cardsPanel;
    private final SegmentedNavigationPanel navigationPanel;
    private final ButtonGroup navigationGroup = new ButtonGroup();
    private final Map<String, JToggleButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> cardViews = new LinkedHashMap<>();
    private final DetailsViewModel detailsViewModel;
    private final AuthenticationViewModel authenticationViewModel;
    private final ViewManagerModel viewManagerModel;
    private final JPanel accountPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
    private final JLabel accountLabel = new JLabel("Guest");
    private LogoutController logoutController;

    /**
     * Creates the details panel and registers it as a listener on the view model.
     *
     * @param detailsViewModel the view model that decides which card is shown
     */
    public DetailsView(DetailsViewModel detailsViewModel) {
        this(detailsViewModel, null, null);
    }

    /**
     * Creates the details panel with account controls.
     *
     * @param detailsViewModel the model that selects the visible card
     * @param authenticationViewModel shared session state; may be null
     * @param viewManagerModel top-level navigation; may be null
     */
    public DetailsView(DetailsViewModel detailsViewModel,
                       AuthenticationViewModel authenticationViewModel,
                       ViewManagerModel viewManagerModel) {
        this.cardLayout = new CardLayout();
        this.cardsPanel = new JPanel(cardLayout);
        this.navigationPanel = new SegmentedNavigationPanel();
        this.detailsViewModel = detailsViewModel;
        this.authenticationViewModel = authenticationViewModel;
        this.viewManagerModel = viewManagerModel;
        this.detailsViewModel.addListener(this);
        setLayout(new BorderLayout());
        setBackground(new Color(247, 248, 250));
        cardsPanel.setOpaque(false);
        navigationPanel.setOpaque(false);

        final JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(Color.WHITE);
        toolbar.setOpaque(true);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(232, 235, 240)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        accountPanel.setOpaque(false);
        accountPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 2));
        toolbar.add(navigationPanel, BorderLayout.CENTER);
        toolbar.add(accountPanel, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);

        if (authenticationViewModel != null) {
            authenticationViewModel.addListener(this);
            accountPanel.add(accountLabel);
            updateAccountControls();
        }
    }

    /**
     * Adds a card to this panel.
     *
     * @param view the view to add
     * @param name the name used to switch to it
     */
    public void addView(JPanel view, String name) {
        cardsPanel.add(view, name);
        cardViews.put(name, view);
        final JToggleButton switchButton = new PillToggleButton(navigationLabel(name));
        switchButton.setForeground(new Color(95, 102, 112));
        switchButton.addActionListener(event -> {
            detailsViewModel.getState().setCurrentViewName(name);
            detailsViewModel.notifyStateChanged();
        });
        navigationGroup.add(switchButton);
        navigationButtons.put(name, switchButton);
        navigationPanel.add(switchButton);
        if (detailsViewModel.getState().getCurrentViewName() == null
                || detailsViewModel.getState().getCurrentViewName().isEmpty()) {
            detailsViewModel.getState().setCurrentViewName(name);
        }
    }

    /**
     * Sets the logout action shown for an authenticated session.
     *
     * @param controller logout controller
     */
    public void setLogoutController(LogoutController controller) {
        logoutController = controller;
        updateAccountControls();
    }

    @Override
    public void stateChanged() {
        final String viewName = detailsViewModel.getState().getCurrentViewName();
        if (viewName != null) {
            cardLayout.show(cardsPanel, viewName);
            final JToggleButton activeButton = navigationButtons.get(viewName);
            if (activeButton != null) {
                activeButton.setSelected(true);
            }
            navigationButtons.forEach((name, button) -> button.setForeground(name.equals(viewName)
                    ? new Color(25, 105, 200) : new Color(95, 102, 112)));
            final JPanel activeCard = cardViews.get(viewName);
            if (activeCard instanceof RefreshableCard refreshableCard) {
                refreshableCard.onShown();
            }
        }
        updateAccountControls();
    }

    /** Switches to a details card by its registered name. */
    public void showView(String name) {
        if (cardViews.containsKey(name)) {
            detailsViewModel.getState().setCurrentViewName(name);
            detailsViewModel.notifyStateChanged();
        }
    }

    private static String navigationLabel(String name) {
        return switch (name.toLowerCase(java.util.Locale.ROOT)) {
            case "reviews" -> "Reviews";
            case "post review" -> "Write review";
            case "add menu item" -> "Menu";
            default -> name.isEmpty() ? name
                    : Character.toUpperCase(name.charAt(0)) + name.substring(1);
        };
    }

    @Override
    public void authenticationChanged() {
        updateAccountControls();
    }

    private void updateAccountControls() {
        if (authenticationViewModel == null || viewManagerModel == null) {
            return;
        }
        accountPanel.removeAll();
        if (authenticationViewModel.getCurrentUser() == null) {
            accountLabel.setText("Guest");
            styleAccountLabel();
            accountPanel.add(accountLabel);
            final JButton loginButton = new PillActionButton("Sign in", true);
            loginButton.addActionListener(event -> {
                viewManagerModel.setState(AppViewName.LOGIN);
                viewManagerModel.notifyViewChanged();
            });
            accountPanel.add(loginButton);
        } else {
            accountLabel.setText("@" + authenticationViewModel.getCurrentUser().getUserName());
            styleAccountLabel();
            accountPanel.add(accountLabel);
            if (logoutController != null) {
                final JButton logoutButton = new PillActionButton("Sign out", false);
                logoutButton.addActionListener(event -> logoutController.execute());
                accountPanel.add(logoutButton);
            }
        }
        accountPanel.revalidate();
        accountPanel.repaint();
    }

    private void styleAccountLabel() {
        accountLabel.setFont(accountLabel.getFont().deriveFont(12f));
        accountLabel.setForeground(new Color(83, 91, 102));
    }

}
