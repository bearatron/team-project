package view.components;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

/** JScrollPane styled with a narrow, unobtrusive scrollbar. */
public class ModernScrollPane extends JScrollPane {
    /** Creates a scroll pane for vertically scrolling content. */
    public ModernScrollPane(Component view) {
        super(view, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        setBorder(BorderFactory.createEmptyBorder());
        setOpaque(false);
        setBackground(new Color(247, 248, 250));
        getViewport().setOpaque(false);
        getVerticalScrollBar().setUI(new ModernScrollbarUi());
        getVerticalScrollBar().setOpaque(false);
        getVerticalScrollBar().setUnitIncrement(22);
    }
}
