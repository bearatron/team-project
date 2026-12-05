package view.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JToggleButton;

/** Minimal rounded tab button for the details navigation. */
public class PillToggleButton extends JToggleButton {
    private static final Color ACTIVE = Color.WHITE;
    private static final Color HOVER = new Color(231, 235, 241);
    private boolean hovered;

    /** Creates a compact tab with custom selected and hover states. */
    public PillToggleButton(String text) {
        super(text);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        setFocusPainted(false);
        setFont(getFont().deriveFont(12f));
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
        if (isSelected() || hovered) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(isSelected() ? ACTIVE : HOVER);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g.dispose();
        }
        super.paintComponent(graphics);
    }
}
