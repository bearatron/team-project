package view;

import entities.UserType;
import interface_adapter.ViewManagerModel;
import interface_adapter.top_bar.TopBarState;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.top_bar.TopBarViewModelListener;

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
                topBarViewModel.getState().setUser("alice (guest)", UserType.REVIEWER);
                topBarViewModel.notifyUserChanged();
//                viewManagerModel.setState(AppViewName.LOGIN);
//                viewManagerModel.notifyViewChanged();
            }
        });

        signupButton = new JButton("Sign Up");
        signupButton.addActionListener(e -> {
            topBarViewModel.getState().setUser("bob (owner)", UserType.OWNER);
            topBarViewModel.notifyUserChanged();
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
            topBarViewModel.getState().resetUser();
            topBarViewModel.notifyUserChanged();
            System.out.println("Logout button clicked");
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
            System.out.println("Edit truck button clicked");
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
