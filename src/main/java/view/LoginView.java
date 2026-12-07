package view;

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
    private final AuthenticationFormPanel formPanel;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private LoginController controller;
    private Runnable closeAction = () -> { };
    private Runnable signUpAction = () -> { };

    /**
     * Creates the login form.
     *
     * @param authenticationViewModel shared session and message state
     */
    public LoginView(AuthenticationViewModel authenticationViewModel) {
        this.authenticationViewModel = authenticationViewModel;
        this.formPanel = new AuthenticationFormPanel("Welcome back",
                "Sign in to share reviews and explore local food trucks.");
        authenticationViewModel.addListener(this);
        formPanel.addField("Username", usernameField);
        formPanel.addField("Password", passwordField);

        final JButton loginButton = new PillActionButton("Log in", true);
        loginButton.addActionListener(event -> logIn());
        formPanel.setPrimaryAction(loginButton);

        final JButton signUpButton = new PillActionButton("Create account", false);
        signUpButton.addActionListener(event -> signUpAction.run());
        formPanel.addSecondaryAction(signUpButton);

        final JButton cancelButton = new PillActionButton("Cancel", false);
        cancelButton.addActionListener(event -> closeAction.run());
        formPanel.addSecondaryAction(cancelButton);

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

    /** Sets the action that closes the login popup. */
    public void setCloseAction(Runnable action) {
        closeAction = action;
    }

    /**
     * Sets the action that opens the signup dialog.
     *
     * @param action signup navigation action
     */
    public void setSignUpAction(Runnable action) {
        signUpAction = action;
    }

    /** Clears the password and stale errors when opening or closing the dialog. */
    public void clearTransientState() {
        passwordField.setText("");
        authenticationViewModel.clearErrorMessage();
    }

    private void logIn() {
        if (controller != null) {
            final String password = new String(passwordField.getPassword());
            passwordField.setText("");
            controller.execute(usernameField.getText(), password);
        }
    }

    @Override
    public void authenticationChanged() {
        formPanel.setMessage(authenticationViewModel.getMessage(),
                authenticationViewModel.isError());
        if (authenticationViewModel.getCurrentUser() != null) {
            closeAction.run();
        }
    }
}
