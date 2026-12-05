package view;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.AuthenticationViewModelListener;
import interface_adapter.authentication.LoginController;
import view.components.AuthenticationFormPanel;
import view.components.PillActionButton;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** A Swing login form for reviewer and owner accounts. */
public class LoginView extends JPanel implements AuthenticationViewModelListener {
    private final AuthenticationViewModel authenticationViewModel;
    private final ViewManagerModel viewManagerModel;
    private final AuthenticationFormPanel formPanel;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private LoginController controller;

    /**
     * Creates the login form.
     *
     * @param authenticationViewModel shared session and message state
     * @param viewManagerModel top-level navigation
     */
    public LoginView(AuthenticationViewModel authenticationViewModel,
                     ViewManagerModel viewManagerModel) {
        this.authenticationViewModel = authenticationViewModel;
        this.viewManagerModel = viewManagerModel;
        this.formPanel = new AuthenticationFormPanel("Welcome back",
                "Sign in to share reviews and explore local food trucks.");
        authenticationViewModel.addListener(this);
        formPanel.addField("Username", usernameField);
        formPanel.addField("Password", passwordField);

        final JButton loginButton = new PillActionButton("Log in", true);
        loginButton.addActionListener(event -> logIn());
        formPanel.setPrimaryAction(loginButton);

        final JButton signUpButton = new PillActionButton("Create account", false);
        signUpButton.addActionListener(event -> showView(AppViewName.SIGNUP));
        formPanel.addSecondaryAction(signUpButton);

        final JButton guestButton = new PillActionButton("Continue as guest", false);
        guestButton.addActionListener(event -> showView(AppViewName.DUAL_PANE));
        formPanel.addSecondaryAction(guestButton);

        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
    }

    /**
     * Connects this view to the login controller.
     *
     * @param loginController login action
     */
    public void setController(LoginController loginController) {
        controller = loginController;
    }

    private void logIn() {
        if (controller != null) {
            controller.execute(usernameField.getText(), new String(passwordField.getPassword()));
            passwordField.setText("");
        }
    }

    private void showView(AppViewName viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void authenticationChanged() {
        formPanel.setMessage(authenticationViewModel.getMessage(),
                authenticationViewModel.isError());
    }
}
