package view;

import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.AuthenticationViewModelListener;
import interface_adapter.authentication.LoginController;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** A Swing login form for reviewer and owner accounts. */
public class LoginView extends JPanel implements AuthenticationViewModelListener {
    private final AuthenticationViewModel authenticationViewModel;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel messageLabel = new JLabel(" ");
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
        authenticationViewModel.addListener(this);

        final JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        final JButton loginButton = new JButton("Log in");
        loginButton.addActionListener(event -> logIn());
        final JButton signUpButton = new JButton("Create account");
        signUpButton.addActionListener(event -> signUpAction.run());
        final JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(event -> closeAction.run());

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(loginButton);
        actions.add(signUpButton);
        actions.add(cancelButton);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));
        add(new JLabel("Food Truck Finder — Log in", JLabel.CENTER), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        final JPanel footer = new JPanel(new BorderLayout());
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Connects this view to the login controller.
     *
     * @param loginController login action
     */
    public void setController(LoginController loginController) {
        controller = loginController;
    }

    /**
     * Sets the action that closes the login dialog.
     *
     * @param action dialog close action
     */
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
        final String message = authenticationViewModel.getMessage();
        messageLabel.setText(message == null ? " " : message);
        messageLabel.setForeground(authenticationViewModel.isError()
                ? java.awt.Color.RED : java.awt.Color.DARK_GRAY);
        if (authenticationViewModel.getCurrentUser() != null) {
            closeAction.run();
        }
    }
}
