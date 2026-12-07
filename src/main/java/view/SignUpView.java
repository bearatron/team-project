package view;

import entities.UserType;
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
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField repeatedPasswordField = new JPasswordField(20);
    private final JComboBox<UserType> userTypeField = new JComboBox<>(UserType.values());
    private final JTextField truckNameField = new JTextField(20);
    private final JLabel messageLabel = new JLabel(" ");
    private SignUpController controller;
    private Runnable closeAction = () -> { };

    /**
     * Creates the registration form.
     *
     * @param authenticationViewModel shared session and message state
     */
    public SignUpView(AuthenticationViewModel authenticationViewModel) {
        this.authenticationViewModel = authenticationViewModel;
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

        final JLabel truckNameLabel = new JLabel("Truck name (optional):");
        truckNameLabel.setLabelFor(truckNameField);
        truckNameField.setToolTipText("A numbered name is used if the name is blank or taken.");
        userTypeField.addActionListener(event -> {
            if (userTypeField.getSelectedItem() == UserType.OWNER) {
                form.add(truckNameLabel);
                form.add(truckNameField);
            } else {
                form.remove(truckNameLabel);
                form.remove(truckNameField);
            }
            form.revalidate();
            form.repaint();
        });

        final JButton createButton = new JButton("Create account");
        createButton.addActionListener(event -> signUp());
        final JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(event -> closeAction.run());

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(createButton);
        actions.add(cancelButton);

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

    /**
     * Sets the action that closes the sign-up dialog.
     *
     * @param action dialog close action
     */
    public void setCloseAction(Runnable action) {
        closeAction = action;
    }

    /** Clears passwords, the truck name, and stale errors when opening or closing the dialog. */
    public void clearTransientState() {
        clearPasswordFields();
        truckNameField.setText("");
        authenticationViewModel.clearErrorMessage();
    }

    private void signUp() {
        if (controller != null) {
            final String password = new String(passwordField.getPassword());
            final String repeatedPassword = new String(repeatedPasswordField.getPassword());
            clearPasswordFields();
            final UserType userType = (UserType) userTypeField.getSelectedItem();
            final String truckName = userType == UserType.OWNER ? truckNameField.getText() : "";
            controller.execute(usernameField.getText(), password, repeatedPassword, userType, truckName);
        }
    }

    private void clearPasswordFields() {
        passwordField.setText("");
        repeatedPasswordField.setText("");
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
