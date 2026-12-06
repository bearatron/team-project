package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Layout helpers shared by the forms in the details pane. The pane is only
 * half the window wide, so these keep labels readable and let fields stretch.
 */
final class FormRows {
    private static final int GRID_GAP = 8;

    private FormRows() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Adds one label and its component to a form. The label keeps its full
     * width, and the component takes up the rest of the row, so the form fits
     * the narrow details pane without cutting off any text.
     *
     * @param form the form panel, which uses a GridBagLayout
     * @param row the row index
     * @param labelText the text of the label
     * @param component the field or label shown next to it
     */
    static void addFormRow(JPanel form, int row, String labelText, JComponent component) {
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.LINE_END;
        labelConstraints.insets = new Insets(GRID_GAP / 2, 0, GRID_GAP / 2, GRID_GAP);
        form.add(new JLabel(labelText), labelConstraints);

        final GridBagConstraints componentConstraints = new GridBagConstraints();
        componentConstraints.gridx = 1;
        componentConstraints.gridy = row;
        componentConstraints.weightx = 1.0;
        componentConstraints.fill = GridBagConstraints.HORIZONTAL;
        componentConstraints.insets = new Insets(GRID_GAP / 2, 0, GRID_GAP / 2, 0);
        form.add(component, componentConstraints);
    }

    /**
     * Wraps a component in a row that stretches to the panel's full width but
     * keeps its own height, so BoxLayout does not stretch it vertically.
     *
     * @param component the component to wrap
     * @return the row panel
     */
    static JPanel stretchedRow(JComponent component) {
        final JPanel row = new JPanel(new BorderLayout());
        row.add(component, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    /**
     * Wraps components in a row that centers them, for titles, buttons and
     * messages. The row keeps its own height inside a BoxLayout.
     *
     * @param components the components to center, left to right
     * @return the row panel
     */
    static JPanel centeredRow(JComponent... components) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        for (JComponent component : components) {
            row.add(component);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }
}
