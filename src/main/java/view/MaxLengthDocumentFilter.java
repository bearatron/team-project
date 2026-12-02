package view;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Blocks any change that would make the text longer than a maximum length.
 */
public class MaxLengthDocumentFilter extends DocumentFilter {
    private final int maxLength;

    /**
     * Creates a filter with the given maximum length.
     *
     * @param maxLength the maximum number of characters allowed
     */
    public MaxLengthDocumentFilter(int maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
            throws BadLocationException {
        replace(fb, offset, 0, text, attr);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text,
                        AttributeSet attrs) throws BadLocationException {
        int insertedLength = 0;
        if (text != null) {
            insertedLength = text.length();
        }
        final int newLength = fb.getDocument().getLength() - length + insertedLength;
        if (newLength <= maxLength) {
            super.replace(fb, offset, length, text, attrs);
        }
    }
}
