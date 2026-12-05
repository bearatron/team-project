package view;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.AuthenticationViewModelListener;
import interface_adapter.authentication.LogoutController;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewModelListener;

import java.awt.*;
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
    private final JPanel navigationPanel;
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
        this.navigationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        this.detailsViewModel = detailsViewModel;
        this.authenticationViewModel = authenticationViewModel;
        this.viewManagerModel = viewManagerModel;
        this.detailsViewModel.addListener(this);
        setLayout(new BorderLayout());

        final JPanel toolbar = new JPanel(new BorderLayout());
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
        final JButton switchButton = new JButton(name);
        switchButton.addActionListener(event -> {
            detailsViewModel.getState().setCurrentViewName(name);
            detailsViewModel.notifyStateChanged();
        });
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
        }
        updateAccountControls();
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
            accountPanel.add(accountLabel);
            final JButton loginButton = new JButton("Log in / Sign up");
            loginButton.addActionListener(event -> {
                viewManagerModel.setState(AppViewName.LOGIN);
                viewManagerModel.notifyViewChanged();
            });
            accountPanel.add(loginButton);
        } else {
            accountLabel.setText(authenticationViewModel.getCurrentUser().getUserName());
            accountPanel.add(accountLabel);
            if (logoutController != null) {
                final JButton logoutButton = new JButton("Log out");
                logoutButton.addActionListener(event -> logoutController.execute());
                accountPanel.add(logoutButton);
            }
        }
        accountPanel.revalidate();
        accountPanel.repaint();
    }

}
