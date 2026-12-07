package view;

import interface_adapter.top_bar.OwnerTruckAction;
import interface_adapter.top_bar.TopBarState;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.top_bar.TopBarViewModelListener;

import java.awt.*;
import javax.swing.*;

/**
 * The bar at the top of the right-hand details panel.
 *
 * <p>The view does not handle its button clicks itself. Code outside the view hooks them up
 * with {@link #setLoginAction}, {@link #setSignupAction}, {@link #setLogoutAction} and
 * {@link #setOwnerTruckAction}. Until an action is set, clicking its button does nothing.
 */
public class TopBarView extends JPanel implements TopBarViewModelListener {
    private final TopBarViewModel topBarViewModel;
    private final CardLayout cardLayout;
    private final JPanel cardPanel;
    private final JLabel reviewerUsernameLabel;
    private final JLabel ownerUsernameLabel;
    private final JButton ownerTruckButton = new JButton();

    private Runnable loginAction = () -> { };
    private Runnable signupAction = () -> { };
    private Runnable logoutAction = () -> { };
    private Runnable ownerTruckAction = () -> { };

    /**
     * Creates the top bar, registers it as a listener on the view model, and shows the card
     * that matches the view model's current state.
     *
     * @param topBarViewModel the view model that holds the logged-in user
     */
    public TopBarView(TopBarViewModel topBarViewModel) {
        this.topBarViewModel = topBarViewModel;
        this.topBarViewModel.addListener(this);

        setLayout(new FlowLayout(FlowLayout.RIGHT));

        final JButton loginButton = new JButton("Login");
        loginButton.addActionListener(event -> loginAction.run());

        final JButton signupButton = new JButton("Sign up");
        signupButton.addActionListener(event -> signupAction.run());

        // A Swing component can only have one parent, so the reviewer and owner cards
        // each need their own Log out button and username label.
        final JButton reviewerLogoutButton = new JButton("Log out");
        reviewerLogoutButton.addActionListener(event -> logoutAction.run());

        final JButton ownerLogoutButton = new JButton("Log out");
        ownerLogoutButton.addActionListener(event -> logoutAction.run());

        ownerTruckButton.addActionListener(event -> ownerTruckAction.run());

        reviewerUsernameLabel = new JLabel();
        ownerUsernameLabel = new JLabel();

        final JPanel guestCard = createCard();
        guestCard.add(loginButton);
        guestCard.add(signupButton);

        final JPanel reviewerCard = createCard();
        reviewerCard.add(reviewerUsernameLabel);
        reviewerCard.add(reviewerLogoutButton);

        final JPanel ownerCard = createCard();
        ownerCard.add(ownerTruckButton);
        ownerCard.add(ownerUsernameLabel);
        ownerCard.add(ownerLogoutButton);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.add(guestCard, TopBarState.GUEST_VIEW);
        cardPanel.add(reviewerCard, TopBarState.REVIEWER_VIEW);
        cardPanel.add(ownerCard, TopBarState.OWNER_VIEW);

        add(cardPanel);

        userChanged();
    }

    /**
     * Sets what happens when the Login button is clicked.
     *
     * @param action the action to run, for example opening the login dialog
     */
    public void setLoginAction(Runnable action) {
        this.loginAction = action;
    }

    /**
     * Sets what happens when the Sign up button is clicked.
     *
     * @param action the action to run, for example opening the signup dialog
     */
    public void setSignupAction(Runnable action) {
        this.signupAction = action;
    }

    /**
     * Sets what happens when either Log out button is clicked.
     *
     * @param action the action to run, for example calling the logout controller
     */
    public void setLogoutAction(Runnable action) {
        this.logoutAction = action;
    }

    /**
     * Sets what happens when the owner's truck action is clicked.
     *
     * @param action the action to run, for example opening the edit truck view
     */
    public void setOwnerTruckAction(Runnable action) {
        this.ownerTruckAction = action;
    }

    /**
     * Updates the username labels and shows the card that matches the logged-in user's type.
     * Shows the guest card when no user is logged in.
     */
    @Override
    public void userChanged() {
        final TopBarState state = topBarViewModel.getState();

        final String usernameText;
        if (state.getUsername() == null) {
            usernameText = "";
        } else {
            usernameText = "@" + state.getUsername();
        }
        reviewerUsernameLabel.setText(usernameText);
        ownerUsernameLabel.setText(usernameText);
        final OwnerTruckAction truckAction = state.getOwnerTruckAction();
        ownerTruckButton.setText(truckAction.getLabel());
        ownerTruckButton.setVisible(truckAction != OwnerTruckAction.NONE);

        cardLayout.show(cardPanel, state.getViewName());
    }

    /**
     * Creates an empty card with right-aligned contents.
     *
     * @return the new card
     */
    private JPanel createCard() {
        return new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    }
}
