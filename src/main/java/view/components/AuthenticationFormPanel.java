package view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;

/** Shared layout and field styling for login and account creation. */
public class AuthenticationFormPanel extends JPanel {
    private static final Color PAGE = new Color(246, 248, 251);
    private static final Color TEXT = new Color(29, 35, 43);
    private static final Color MUTED = new Color(108, 117, 128);
    private static final Color ACCENT = new Color(35, 105, 215);
    private final JPanel fieldsPanel = new JPanel();
    private final JPanel secondaryActions = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
    private final JPanel actionsPanel = new JPanel();
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates a centered authentication form with a shared card and page heading.
     *
     * @param title page title
     * @param subtitle short explanation below the title
     */
    public AuthenticationFormPanel(String title, String subtitle) {
        setLayout(new GridBagLayout());
        setBackground(PAGE);
        setOpaque(true);

        final JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        final JLabel brand = new JLabel("FOOD TRUCK FINDER");
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.setForeground(ACCENT);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 11f));
        addStackItem(content, brand, 8);

        final JLabel titleLabel = new JLabel(title);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(TEXT);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 25f));
        addStackItem(content, titleLabel, 4);

        final JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setForeground(MUTED);
        subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(13f));
        addStackItem(content, subtitleLabel, 14);

        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setOpaque(false);
        final HoverCardPanel formCard = new HoverCardPanel(new BorderLayout(0, 8), 16);
        formCard.add(fieldsPanel, BorderLayout.CENTER);
        messageLabel.setForeground(MUTED);
        messageLabel.setFont(messageLabel.getFont().deriveFont(12f));
        formCard.add(messageLabel, BorderLayout.SOUTH);
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);
        formCard.setMaximumSize(new Dimension(460, Integer.MAX_VALUE));
        addStackItem(content, formCard, 10);

        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setOpaque(false);
        secondaryActions.setOpaque(false);
        actionsPanel.add(secondaryActions);
        actionsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(actionsPanel);

        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(0, 0, 0, 0);
        add(content, constraints);
    }

    /**
     * Adds a labeled, consistently styled input field.
     *
     * @param label field label
     * @param field input control
     */
    public void addField(String label, JComponent field) {
        styleField(field);
        final JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        final JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(MUTED);
        fieldLabel.setFont(fieldLabel.getFont().deriveFont(Font.BOLD, 12f));
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(fieldLabel);
        group.add(Box.createVerticalStrut(4));
        group.add(field);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(group);
        fieldsPanel.add(Box.createVerticalStrut(6));
    }

    /**
     * Sets the main action shown under the form card.
     *
     * @param button primary action
     */
    public void setPrimaryAction(JButton button) {
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(360, 38));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        actionsPanel.add(button, 0);
    }

    /**
     * Adds a secondary action beside other quiet actions.
     *
     * @param button secondary action
     */
    public void addSecondaryAction(JButton button) {
        secondaryActions.add(button);
    }

    /**
     * Displays authentication feedback below the fields.
     *
     * @param message feedback text; may be {@code null}
     * @param error whether the feedback is an error
     */
    public void setMessage(String message, boolean error) {
        messageLabel.setText(message == null ? " " : message);
        messageLabel.setForeground(error ? new Color(174, 46, 52) : MUTED);
    }

    private static void styleField(JComponent field) {
        field.setFont(field.getFont().deriveFont(14f));
        field.setBackground(Color.WHITE);
        if (field instanceof JTextField) {
            field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(216, 222, 230), 1, true),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        } else {
            field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(216, 222, 230), 1, true),
                    BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        }
        field.setPreferredSize(new Dimension(360, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private static void addStackItem(JPanel stack, Component item, int gap) {
        if (item instanceof JComponent component) {
            component.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        stack.add(item);
        if (gap > 0) {
            stack.add(Box.createVerticalStrut(gap));
        }
    }
}
