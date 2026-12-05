package view.components;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Soft neutral container for the details panel's segmented navigation. */
public class SegmentedNavigationPanel extends JPanel {
    private static final Color BACKGROUND = new Color(241, 243, 246);

    /** Creates a left-aligned tab container. */
    public SegmentedNavigationPanel() {
        super(new FlowLayout(FlowLayout.LEFT, 3, 3));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(BACKGROUND);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 17, 17);
        g.dispose();
        super.paintComponent(graphics);
    }
}
