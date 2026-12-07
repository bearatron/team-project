package view;

import interface_adapter.create_truck.CreateTruckController;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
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
    private CreateTruckController controller;
    private String createdTruckName;

    /**
     * Creates a modal truck assignment dialog.
     *
     * @param owner the app window
     */
    public CreateTruckDialog(Window owner) {
        super(owner, "Create my truck", Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        final JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        final JPanel form = new JPanel(new GridBagLayout());
        FormRows.addFormRow(form, 0, "Truck name", nameField);
        content.add(form, BorderLayout.CENTER);

        final JButton cancel = new JButton("Cancel");
        cancel.addActionListener(event -> dispose());
        final JButton submit = new JButton("Create truck");
        submit.addActionListener(event -> controller.execute(nameField.getText()));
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
     * Connects the form to the truck creation controller.
     *
     * @param controller the controller for submitted truck names
     */
    public void setController(CreateTruckController controller) {
        this.controller = controller;
    }

    /**
     * Shows the dialog and returns the created truck's name when it closes.
     *
     * @return the saved truck name, or {@code null} if the dialog was canceled
     */
    public String showDialog() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return createdTruckName;
    }

    /**
     * Closes the form after the truck is saved.
     *
     * @param name the saved truck name
     */
    public void truckCreated(String name) {
        createdTruckName = name;
        dispose();
    }

    /**
     * Shows the error and keeps the name available for correction.
     *
     * @param message the error to show
     */
    public void showError(String message) {
        errorLabel.setText(message);
        nameField.requestFocusInWindow();
        nameField.selectAll();
    }
}
