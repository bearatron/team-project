package view.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Lightweight rounded Swing card with the review screens' hover treatment. */
public class HoverCardPanel extends JPanel {
    private static final Color WHITE = Color.WHITE;
    private static final Color HOVER_FILL = new Color(246, 248, 251);
    private static final Color LINE = new Color(222, 226, 232);
    private static final Color HOVER_LINE = new Color(25, 129, 255);
    private static final int ARC = 14;
    private boolean hovered;

    /** Creates a card with consistent rounded corners and inner spacing. */
    public HoverCardPanel(LayoutManager layout, int padding) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(padding, padding, padding, padding));
    }

    /** Changes the card to its hover colors. */
    public void setHovered(boolean newHovered) {
        if (hovered != newHovered) {
            hovered = newHovered;
            repaint();
        }
    }

    /** Installs hover tracking on this card and its current child components. */
    public void installHoverTracking() {
        final MouseAdapter hoverListener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                setHovered(false);
            }
        };
        attachHoverListener(this, hoverListener);
    }

    private static void attachHoverListener(Container parent, MouseAdapter listener) {
        parent.addMouseListener(listener);
        for (Component child : parent.getComponents()) {
            if (child instanceof Container childContainer) {
                attachHoverListener(childContainer, listener);
            } else {
                child.addMouseListener(listener);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(hovered ? HOVER_FILL : WHITE);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        super.paintComponent(graphics);
        g.dispose();
    }

    @Override
    protected void paintBorder(Graphics graphics) {
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(hovered ? HOVER_LINE : LINE);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        g.dispose();
    }
}
