package view;

import entities.UserType;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.AuthenticationViewModelListener;
import interface_adapter.authentication.SignUpController;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** A Swing form for creating an account. */
public class SignUpView extends JPanel implements AuthenticationViewModelListener {
    private final AuthenticationViewModel authenticationViewModel;
    private final ViewManagerModel viewManagerModel;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField repeatedPasswordField = new JPasswordField(20);
    private final JComboBox<UserType> userTypeField = new JComboBox<>(UserType.values());
    private final JLabel messageLabel = new JLabel(" ");
    private SignUpController controller;

    /**
     * Creates the registration form.
     *
     * @param authenticationViewModel shared session and message state
     * @param viewManagerModel top-level navigation
     */
    public SignUpView(AuthenticationViewModel authenticationViewModel,
                      ViewManagerModel viewManagerModel) {
        this.authenticationViewModel = authenticationViewModel;
        this.viewManagerModel = viewManagerModel;
        authenticationViewModel.addListener(this);

        final JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Account type:"));
        form.add(userTypeField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password (8+ characters):"));
        form.add(passwordField);
        form.add(new JLabel("Repeat password:"));
        form.add(repeatedPasswordField);

        final JButton createButton = new JButton("Create account");
        createButton.addActionListener(event -> signUp());
        final JButton loginButton = new JButton("Back to log in");
        loginButton.addActionListener(event -> showView(AppViewName.LOGIN));
        final JButton guestButton = new JButton("Continue as guest");
        guestButton.addActionListener(event -> showView(AppViewName.DUAL_PANE));

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(createButton);
        actions.add(loginButton);
        actions.add(guestButton);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));
        add(new JLabel("Food Truck Finder — Sign up", JLabel.CENTER), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        final JPanel footer = new JPanel(new BorderLayout());
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    /** Connects this view to the sign-up controller. */
    public void setController(SignUpController signUpController) {
        controller = signUpController;
    }

    private void signUp() {
        if (controller != null) {
            controller.execute(usernameField.getText(), new String(passwordField.getPassword()),
                    new String(repeatedPasswordField.getPassword()),
                    (UserType) userTypeField.getSelectedItem());
            passwordField.setText("");
            repeatedPasswordField.setText("");
        }
    }

    private void showView(AppViewName viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void authenticationChanged() {
        final String message = authenticationViewModel.getMessage();
        messageLabel.setText(message == null ? " " : message);
        messageLabel.setForeground(authenticationViewModel.isError()
                ? java.awt.Color.RED : java.awt.Color.DARK_GRAY);
    }
}
