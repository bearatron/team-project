package view;

import use_case.create_truck.CreateTruckResult;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

/** Prompts an owner for the name of their first truck. */
public class CreateTruckDialog extends JDialog {
    private final JTextField nameField = new JTextField(22);
    private final JLabel errorLabel = new JLabel(" ");
    private boolean created;

    /**
     * Creates a modal truck assignment dialog.
     *
     * @param owner the app window
     * @param createTruck action that attempts to assign a new truck
     */
    public CreateTruckDialog(Window owner, Function<String, CreateTruckResult> createTruck) {
        super(owner, "Create my truck", Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        final JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        final JPanel form = new JPanel(new GridBagLayout());
        FormRows.addFormRow(form, 0, "Truck name (optional)", nameField);
        content.add(new JLabel("Leave the name blank to use a numbered name."), BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);

        final JButton cancel = new JButton("Cancel");
        cancel.addActionListener(event -> dispose());
        final JButton submit = new JButton("Create truck");
        submit.addActionListener(event -> showResult(createTruck.apply(nameField.getText())));
        final JPanel footer = new JPanel(new BorderLayout(8, 8));
        errorLabel.setForeground(Color.RED.darker());
        footer.add(errorLabel, BorderLayout.NORTH);
        footer.add(FormRows.centeredRow(cancel, submit), BorderLayout.SOUTH);
        content.add(footer, BorderLayout.SOUTH);

        setContentPane(content);
        setMinimumSize(new Dimension(460, 175));
        getRootPane().setDefaultButton(submit);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /**
     * Shows the dialog and reports whether the owner created a truck.
     *
     * @return whether the create action succeeded
     */
    public boolean showDialog() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return created;
    }

    private void showResult(CreateTruckResult result) {
        if (result == CreateTruckResult.CREATED) {
            created = true;
            dispose();
            return;
        }
        final String message = switch (result) {
            case NAME_TAKEN -> "That truck name is already taken. Choose another name.";
            case ALREADY_ASSIGNED -> "Your account already has a truck.";
            case OWNER_REQUIRED -> "Log in as an owner to create a truck.";
            default -> "Could not save your truck. Please try again.";
        };
        errorLabel.setText(message);
        nameField.requestFocusInWindow();
        nameField.selectAll();
    }
}
