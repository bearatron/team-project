package view.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Rounded action button for primary actions and quiet account controls. */
public class PillActionButton extends JButton {
    private static final Color PRIMARY = new Color(35, 105, 215);
    private static final Color PRIMARY_HOVER = new Color(27, 88, 188);
    private static final Color QUIET_HOVER = new Color(236, 240, 245);
    private final boolean primary;
    private boolean hovered;

    /** Creates an action button with a filled or quiet style. */
    public PillActionButton(String text, boolean isPrimary) {
        super(text);
        primary = isPrimary;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        setFocusPainted(false);
        setFont(getFont().deriveFont(12f));
        setForeground(primary ? Color.WHITE : new Color(75, 84, 96));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hovered = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (primary || hovered) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(primary ? (hovered ? PRIMARY_HOVER : PRIMARY) : QUIET_HOVER);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g.dispose();
        }
        super.paintComponent(graphics);
    }
}
