package view;

import interface_adapter.view_reviews.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.*;

/**
 * Shows every review of a food truck, newest first, as a list of cards. Each card shows
 * the full review text, the category ratings, the photos and the owner's reply (if any).
 */
public class ViewReviewsView extends JPanel implements ViewReviewsViewModelListener {
    private static final int PADDING = 16;
    private static final int GAP = 8;
    private static final int PHOTO_SIZE = 72;
    private static final int SCROLL_STEP = 16;
    private static final Color REPLY_BACKGROUND = new Color(0xEEF3F8);
    private static final Color BORDER_COLOR = new Color(0xCCCCCC);
    private static final Color MUTED_TEXT = new Color(0x555555);

    private final ViewReviewsViewModel viewModel;
    private ViewReviewsController controller;
    private String truckName = "";

    private final JLabel titleLabel = new JLabel("Reviews");
    private final JPanel list = new JPanel();
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the View Reviews view.
     *
     * @param viewModel the View Reviews view model
     */
    public ViewReviewsView(ViewReviewsViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));

        final JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> loadReviews());

        final JPanel header = new JPanel(new BorderLayout(GAP, GAP));
        header.add(titleLabel, BorderLayout.CENTER);
        header.add(refreshButton, BorderLayout.EAST);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        // The list sits at the top of a panel that follows the width of the scroll pane,
        // so text wraps to the window and the cards never stretch to fill spare height.
        final JPanel listHolder = new WidthTrackingPanel(new BorderLayout());
        listHolder.add(list, BorderLayout.NORTH);
        listHolder.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                // Text wraps differently at the new width, so every card must be measured again
                invalidateTree(list);
                list.revalidate();
            }
        });

        final JScrollPane scrollPane = new JScrollPane(listHolder);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_STEP);

        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);
    }

    /**
     * Sets the controller this view sends user actions to.
     *
     * @param controller the View Reviews controller
     */
    public void setController(ViewReviewsController controller) {
        this.controller = controller;
    }

    /**
     * Sets the truck whose reviews are shown.
     *
     * @param truckName the name of the truck
     */
    public void setTruckName(String truckName) {
        this.truckName = truckName;
    }

    /**
     * Loads and shows the reviews of the truck. Call this when the screen is shown.
     */
    public void loadReviews() {
        if (controller != null) {
            controller.execute(truckName);
        }
    }

    @Override
    public void stateChanged() {
        final ViewReviewsState state = viewModel.getState();

        list.removeAll();
        if (state.getTruckName() == null || state.getTruckName().isEmpty()) {
            titleLabel.setText("Reviews");
        } else {
            titleLabel.setText("Reviews for " + state.getTruckName());
        }

        for (ReviewEntry entry : state.getReviews()) {
            list.add(buildCard(entry));
            list.add(Box.createVerticalStrut(GAP));
        }

        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        } else if (state.getReviews().isEmpty()) {
            messageLabel.setForeground(Color.BLACK);
            messageLabel.setText("No reviews yet.");
        } else {
            messageLabel.setText(" ");
        }

        list.revalidate();
        list.repaint();
    }

    private JPanel buildCard(ReviewEntry entry) {
        final JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JTextArea header = wrappedText(entry.header(), null);
        header.setFont(header.getFont().deriveFont(Font.BOLD));
        addLeft(card, header);

        if (!entry.ratings().isEmpty()) {
            final JTextArea ratings = wrappedText(entry.ratings(), null);
            ratings.setForeground(MUTED_TEXT);
            addLeft(card, ratings);
        }

        if (!entry.text().isEmpty()) {
            addLeft(card, wrappedText(entry.text(), null));
        }

        if (!entry.photos().isEmpty()) {
            addLeft(card, buildPhotos(entry));
        }

        if (entry.hasReply()) {
            addLeft(card, buildReply(entry));
        }
        return card;
    }

    private JPanel buildPhotos(ReviewEntry entry) {
        final JPanel photos = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, GAP));
        for (Image photo : entry.photos()) {
            final Image scaled = photo.getScaledInstance(
                    PHOTO_SIZE, PHOTO_SIZE, Image.SCALE_SMOOTH);
            photos.add(new JLabel(new ImageIcon(scaled)));
        }
        return photos;
    }

    private JPanel buildReply(ReviewEntry entry) {
        final JPanel reply = new JPanel();
        reply.setLayout(new BoxLayout(reply, BoxLayout.Y_AXIS));
        reply.setBackground(REPLY_BACKGROUND);
        reply.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));

        final JTextArea replyHeader = wrappedText(entry.replyHeader(), REPLY_BACKGROUND);
        replyHeader.setFont(replyHeader.getFont().deriveFont(Font.BOLD));
        addLeft(reply, replyHeader);
        addLeft(reply, wrappedText(entry.replyText(), REPLY_BACKGROUND));
        return reply;
    }

    private static JTextArea wrappedText(String text, Color background) {
        final JTextArea area = new WrappingTextArea(text);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setBorder(BorderFactory.createEmptyBorder());
        if (background == null) {
            area.setOpaque(false);
        } else {
            area.setBackground(background);
        }
        return area;
    }

    private static void invalidateTree(Container container) {
        container.invalidate();
        for (Component child : container.getComponents()) {
            if (child instanceof Container childContainer) {
                invalidateTree(childContainer);
            }
        }
    }

    private static void addLeft(JPanel panel, JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(component);
    }

    /**
     * A text area that wraps to the width of the list it is in, and is exactly as tall as its
     * wrapped text. Swing text areas normally measure themselves before they know that width.
     */
    private static class WrappingTextArea extends JTextArea {
        // Never shown; only used to measure how tall text is at a given width
        private static final JTextArea MEASURER = new JTextArea();

        WrappingTextArea(String text) {
            super(text);
        }

        @Override
        public Dimension getPreferredSize() {
            final Container holder = SwingUtilities.getAncestorOfClass(
                    WidthTrackingPanel.class, this);
            if (holder == null || holder.getWidth() <= 0) {
                return super.getPreferredSize();
            }

            int width = holder.getWidth();
            for (Container c = getParent(); c != null && c != holder; c = c.getParent()) {
                final Insets insets = c.getInsets();
                width -= insets.left + insets.right;
            }
            if (width <= 0) {
                return super.getPreferredSize();
            }

            MEASURER.setLineWrap(true);
            MEASURER.setWrapStyleWord(true);
            MEASURER.setFont(getFont());
            MEASURER.setText(getText());
            MEASURER.setSize(width, Short.MAX_VALUE);
            return new Dimension(width, MEASURER.getPreferredSize().height);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    /**
     * A panel that is always as wide as the scroll pane showing it.
     */
    private static class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return SCROLL_STEP;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            if (orientation == SwingConstants.VERTICAL) {
                return visible.height;
            }
            return visible.width;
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
}
