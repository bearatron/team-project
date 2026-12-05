package view.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Narrow scrollbar with a quiet track and rounded thumb. */
public class ModernScrollbarUi extends BasicScrollBarUI {
    private static final int BAR_WIDTH = 8;
    private static final Color THUMB = new Color(194, 201, 210);
    private static final Color THUMB_HOVER = new Color(132, 143, 158);

    /** Creates a custom scrollbar delegate. */
    public ModernScrollbarUi() {
    }

    @Override
    public Dimension getPreferredSize(JComponent component) {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL
                ? new Dimension(BAR_WIDTH, 0)
                : new Dimension(0, BAR_WIDTH);
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return invisibleButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return invisibleButton();
    }

    @Override
    protected Dimension getMaximumThumbSize() {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL
                ? new Dimension(BAR_WIDTH, Integer.MAX_VALUE)
                : new Dimension(Integer.MAX_VALUE, BAR_WIDTH);
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL
                ? new Dimension(BAR_WIDTH, BAR_WIDTH * 2)
                : new Dimension(BAR_WIDTH * 2, BAR_WIDTH);
    }

    @Override
    protected void paintTrack(Graphics graphics, JComponent component, Rectangle bounds) {
        // Leave the track transparent so it does not create a dark rail.
    }

    @Override
    protected void paintThumb(Graphics graphics, JComponent component, Rectangle bounds) {
        if (bounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(isThumbRollover() ? THUMB_HOVER : THUMB);
        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            g.fillRoundRect(bounds.x + 2, bounds.y + 2, Math.max(3, bounds.width - 4),
                    Math.max(8, bounds.height - 4), 8, 8);
        } else {
            g.fillRoundRect(bounds.x + 2, bounds.y + 2, Math.max(8, bounds.width - 4),
                    Math.max(3, bounds.height - 4), 8, 8);
        }
        g.dispose();
    }

    private static JButton invisibleButton() {
        final JButton button = new JButton();
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusable(false);
        button.setPreferredSize(new Dimension(0, 0));
        button.setMinimumSize(new Dimension(0, 0));
        button.setMaximumSize(new Dimension(0, 0));
        return button;
    }
}
