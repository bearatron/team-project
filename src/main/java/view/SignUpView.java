package view;

import entities.UserType;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.AuthenticationViewModelListener;
import interface_adapter.authentication.SignUpController;
import view.components.AuthenticationFormPanel;
import view.components.PillActionButton;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** A Swing form for creating an account. */
public class SignUpView extends JPanel implements AuthenticationViewModelListener {
    private final AuthenticationViewModel authenticationViewModel;
    private final AuthenticationFormPanel formPanel;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField repeatedPasswordField = new JPasswordField();
    private final JComboBox<UserType> userTypeField = new JComboBox<>(UserType.values());
    private SignUpController controller;
    private Runnable closeAction = () -> { };

    /**
     * Creates the registration form.
     *
     * @param authenticationViewModel shared session and message state
     */
    public SignUpView(AuthenticationViewModel authenticationViewModel) {
        this.authenticationViewModel = authenticationViewModel;
        this.formPanel = new AuthenticationFormPanel("Create your account",
                "Join the community and help others find great food.");
        authenticationViewModel.addListener(this);
        userTypeField.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                           int index, boolean selected,
                                                           boolean focused) {
                final JLabel label = (JLabel) super.getListCellRendererComponent(list, value,
                        index, selected, focused);
                if (value == UserType.REVIEWER) {
                    label.setText("Reviewer");
                } else if (value == UserType.OWNER) {
                    label.setText("Food truck owner");
                }
                return label;
            }
        });

        formPanel.addField("Account type", userTypeField);
        formPanel.addField("Username", usernameField);
        formPanel.addField("Password · at least 8 characters", passwordField);
        formPanel.addField("Repeat password", repeatedPasswordField);

        final JButton createButton = new PillActionButton("Create account", true);
        createButton.addActionListener(event -> signUp());
        formPanel.setPrimaryAction(createButton);

        final JButton cancelButton = new PillActionButton("Cancel", false);
        cancelButton.addActionListener(event -> closeAction.run());
        formPanel.addSecondaryAction(cancelButton);

        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
    }

    /**
     * Connects this view to the sign-up controller.
     *
     * @param signUpController registration action
     */
    public void setController(SignUpController signUpController) {
        controller = signUpController;
    }

    /** Sets the action that closes the account creation popup. */
    public void setCloseAction(Runnable action) {
        closeAction = action;
    }

    /** Clears passwords and stale errors when opening or closing the dialog. */
    public void clearTransientState() {
        clearPasswordFields();
        authenticationViewModel.clearErrorMessage();
    }

    private void signUp() {
        if (controller != null) {
            final String password = new String(passwordField.getPassword());
            final String repeatedPassword = new String(repeatedPasswordField.getPassword());
            clearPasswordFields();
            controller.execute(usernameField.getText(), password, repeatedPassword,
                    (UserType) userTypeField.getSelectedItem());
        }
    }

    private void clearPasswordFields() {
        passwordField.setText("");
        repeatedPasswordField.setText("");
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
