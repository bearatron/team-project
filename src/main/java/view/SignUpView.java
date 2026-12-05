package view;

import entities.UserType;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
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
    private final ViewManagerModel viewManagerModel;
    private final AuthenticationFormPanel formPanel;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField repeatedPasswordField = new JPasswordField();
    private final JComboBox<UserType> userTypeField = new JComboBox<>(UserType.values());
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

        final JButton loginButton = new PillActionButton("Back to log in", false);
        loginButton.addActionListener(event -> showView(AppViewName.LOGIN));
        formPanel.addSecondaryAction(loginButton);

        final JButton guestButton = new PillActionButton("Continue as guest", false);
        guestButton.addActionListener(event -> showView(AppViewName.DUAL_PANE));
        formPanel.addSecondaryAction(guestButton);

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
        formPanel.setMessage(authenticationViewModel.getMessage(),
                authenticationViewModel.isError());
    }
}
