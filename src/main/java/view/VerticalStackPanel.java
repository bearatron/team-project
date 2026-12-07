package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * A panel that stacks rows from top to bottom, for use inside a scroll pane.
 *
 * <p>The rows keep their preferred heights, and they are as wide as the scroll pane,
 * so text that wraps (like menu item descriptions) wraps at the visible width instead
 * of scrolling sideways.
 */
class VerticalStackPanel extends JPanel implements Scrollable {
    private static final int SCROLL_UNIT = 16;

    private final JPanel rows = new JPanel();

    /**
     * Creates an empty stack.
     */
    VerticalStackPanel() {
        super(new BorderLayout());
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setOpaque(false);
        // in NORTH, the rows keep their preferred heights instead of stretching
        add(rows, BorderLayout.NORTH);
    }

    /**
     * Adds a row below the existing rows.
     *
     * @param row the row to add
     */
    void addRow(JComponent row) {
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        rows.add(row);
    }

    /**
     * Removes every row.
     */
    void clearRows() {
        rows.removeAll();
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return SCROLL_UNIT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return visibleRect.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
