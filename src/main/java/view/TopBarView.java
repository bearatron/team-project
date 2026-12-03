package view;

import entities.Location;
import entities.UserType;
import interface_adapter.ViewManagerModel;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.edit_truck.EditTruckViewModel;
import interface_adapter.map.MapViewModel;
import interface_adapter.top_bar.TopBarState;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.top_bar.TopBarViewModelListener;
import use_case.map.TruckMapInfo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TopBarView extends JPanel implements TopBarViewModelListener {
    private final TopBarViewModel topBarViewModel;
    private final CardLayout cardLayout;
    private final JButton reviewerButton;
    private final JButton ownerButton;
    private final JButton loginButton;
    private final JButton signupButton;
    private final JButton editTruckButton;
    private final Color bgColor = Color.WHITE;

    // Temporary until the owner's truck can be looked up from their account
    private static final String DEMO_TRUCK_ID = "a1";

    private EditTruckViewModel editTruckViewModel;
    private MapViewModel mapViewModel;
    private DetailsViewModel detailsViewModel;

    // TODO: add fields and setters for: LoginController, LogoutController, SignupController

    public TopBarView(TopBarViewModel topBarViewModel, ViewManagerModel viewManagerModel) {
        this.topBarViewModel = topBarViewModel;
        topBarViewModel.addListener(this);
        cardLayout = new CardLayout();
        setLayout(cardLayout);

        // guest (not logged in)
        loginButton = new JButton("Login");
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // TODO: remove once login implemented
                topBarViewModel.getState().setUser("alice (guest)", UserType.REVIEWER);
                topBarViewModel.notifyUserChanged();
                // end of temporary code

//                viewManagerModel.setState(AppViewName.LOGIN);
//                viewManagerModel.notifyViewChanged();
            }
        });

        signupButton = new JButton("Sign Up");
        signupButton.addActionListener(e -> {
            // TODO: remove once signup implemented
            topBarViewModel.getState().setUser("bob (owner)", UserType.OWNER);
            topBarViewModel.notifyUserChanged();
            // end of temporary code

//                viewManagerModel.setState(AppViewName.SIGNUP);
//                viewManagerModel.notifyViewChanged();
        });

        JPanel guest = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        guest.add(loginButton);
        guest.add(signupButton);

        // logged in
        JPopupMenu menu = new JPopupMenu();
        JMenuItem logOut = new JMenuItem("Log out");
        logOut.addActionListener(e -> {
            // TODO: remove when logout is implemented
            topBarViewModel.getState().resetUser();
            topBarViewModel.notifyUserChanged();
            // end of temporary code

            leaveEditMode();
            topBarViewModel.getState().resetUser();
            topBarViewModel.notifyUserChanged();
        });
        menu.add(logOut);
        reviewerButton = new JButton();
        reviewerButton.addActionListener(e ->
                menu.show(reviewerButton, 0, reviewerButton.getHeight()));
        ownerButton = new JButton();
        ownerButton.addActionListener(e ->
                menu.show(ownerButton, 0, ownerButton.getHeight()));

        editTruckButton = new JButton("Edit my truck");
        editTruckButton.addActionListener(e -> {
            enterEditMode();
        });

        JPanel reviewer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        reviewer.add(reviewerButton);
        JPanel owner = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        owner.add(editTruckButton);
        owner.add(ownerButton);

        guest.setBackground(bgColor);
        owner.setBackground(bgColor);
        reviewer.setBackground(bgColor);
        add(guest, TopBarState.GUEST_VIEW);
        add(reviewer, TopBarState.REVIEWER_VIEW);
        add(owner, TopBarState.OWNER_VIEW);
        cardLayout.show(this, TopBarState.GUEST_VIEW);
    }

    /**
     * Sets the view models needed to enter and leave edit truck mode.
     *
     * @param editTruckViewModel the Edit Truck view model
     * @param mapViewModel the Map view model, used to select the owner's truck
     * @param detailsViewModel the Details view model, used to show the edit panel
     */
    public void setEditTruckDependencies(
            EditTruckViewModel editTruckViewModel,
            MapViewModel mapViewModel,
            DetailsViewModel detailsViewModel
    ) {
        this.editTruckViewModel = editTruckViewModel;
        this.mapViewModel = mapViewModel;
        this.detailsViewModel = detailsViewModel;
    }

    private void enterEditMode() {
        if (editTruckViewModel == null) {
            return;
        }

        // TODO: replace DEMO_TRUCK_ID with the logged-in owner's truck
        TruckMapInfo truck = null;
        for (TruckMapInfo candidate : mapViewModel.getState().getTrucks()) {
            if (candidate.id().equals(DEMO_TRUCK_ID)) {
                truck = candidate;
                break;
            }
        }
        if (truck == null) {
            return;
        }

        // 1. start editing from the truck's saved location
        editTruckViewModel.getState().startEditing(truck.id(), truck.name(),
                new Location(truck.latitude(), truck.longitude()));

        // 2. select the owner's truck on the map
        mapViewModel.getState().setSelectedTruckId(truck.id());
        mapViewModel.notifySelectionChanged();

        // 3. let the edit panel and the map react to the new edit state
        editTruckViewModel.notifyStateChanged();

        // 4. show the edit truck panel on the right
        detailsViewModel.getState().setCurrentViewName(EditTruckViewModel.VIEW_NAME);
        detailsViewModel.notifyStateChanged();
    }

    private void leaveEditMode() {
        if (editTruckViewModel == null || !editTruckViewModel.getState().isEditing()) {
            return;
        }
        editTruckViewModel.getState().stopEditing();
        editTruckViewModel.notifyStateChanged();

        mapViewModel.getState().setSelectedTruckId(null);
        mapViewModel.notifySelectionChanged();

        detailsViewModel.getState().setCurrentViewName("");
        detailsViewModel.notifyStateChanged();
    }

    @Override
    public void userChanged() {
        TopBarState state = topBarViewModel.getState();
        UserType userType = state.getUserType();

        switch (userType) {
            case REVIEWER -> {
                reviewerButton.setText(state.getUsername() + " \u25BE");
                cardLayout.show(this, TopBarState.REVIEWER_VIEW);
            }
            case OWNER -> {
                ownerButton.setText(state.getUsername() + " \u25BE");
                cardLayout.show(this, TopBarState.OWNER_VIEW);
            }
            case null -> cardLayout.show(this, TopBarState.GUEST_VIEW);
        }
    }
}
