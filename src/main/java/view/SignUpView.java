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

/** A Swing form for reviewer or food truck owner registration. */
public class SignUpView extends JPanel implements AuthenticationViewModelListener {
    private final AuthenticationViewModel authenticationViewModel;
    private final ViewManagerModel viewManagerModel;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField repeatedPasswordField = new JPasswordField(20);
    private final JComboBox<UserType> userTypeField = new JComboBox<>(UserType.values());
    private final JTextField truckNameField = new JTextField(20);
    private final JTextField cuisinesField = new JTextField(20);
    private final JTextField minimumPriceField = new JTextField("0.00", 20);
    private final JTextField maximumPriceField = new JTextField("10.00", 20);
    private final JTextField latitudeField = new JTextField("43.6629", 20);
    private final JTextField longitudeField = new JTextField("-79.3957", 20);
    private final JPanel ownerFields = new JPanel(new GridLayout(0, 2, 8, 8));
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
        userTypeField.addActionListener(event -> updateOwnerFields());

        final JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Account type:"));
        form.add(userTypeField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password (8+ characters):"));
        form.add(passwordField);
        form.add(new JLabel("Repeat password:"));
        form.add(repeatedPasswordField);

        ownerFields.add(new JLabel("Food truck name:"));
        ownerFields.add(truckNameField);
        ownerFields.add(new JLabel("Cuisines (comma-separated):"));
        ownerFields.add(cuisinesField);
        ownerFields.add(new JLabel("Minimum price:"));
        ownerFields.add(minimumPriceField);
        ownerFields.add(new JLabel("Maximum price:"));
        ownerFields.add(maximumPriceField);
        ownerFields.add(new JLabel("Latitude:"));
        ownerFields.add(latitudeField);
        ownerFields.add(new JLabel("Longitude:"));
        ownerFields.add(longitudeField);

        final JButton createButton = new JButton("Sign up");
        createButton.addActionListener(event -> signUp());
        final JButton backButton = new JButton("Back to log in");
        backButton.addActionListener(event -> showLogin());
        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(createButton);
        actions.add(backButton);

        final JPanel content = new JPanel(new BorderLayout(8, 8));
        content.add(form, BorderLayout.NORTH);
        content.add(ownerFields, BorderLayout.CENTER);
        content.add(messageLabel, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(24, 60, 24, 60));
        add(new JLabel("Food Truck Finder — Sign up", JLabel.CENTER), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        updateOwnerFields();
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
                    (UserType) userTypeField.getSelectedItem(), truckNameField.getText(),
                    cuisinesField.getText(), minimumPriceField.getText(),
                    maximumPriceField.getText(), latitudeField.getText(),
                    longitudeField.getText());
            passwordField.setText("");
            repeatedPasswordField.setText("");
        }
    }

    private void updateOwnerFields() {
        ownerFields.setVisible(userTypeField.getSelectedItem() == UserType.OWNER);
        revalidate();
        repaint();
    }

    private void showLogin() {
        viewManagerModel.setState(AppViewName.LOGIN);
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
