package view;

import java.util.Objects;
import java.util.regex.Pattern;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Only allows text that looks like a price: digits, at most one decimal point,
 * and at most two digits after it (e.g. "5", "5.", "5.5", "5.50").
 */
public class PriceDocumentFilter extends DocumentFilter {
    private static final Pattern PRICE_PATTERN = Pattern.compile("\\d*(\\.\\d{0,2})?");

    @Override
    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
            throws BadLocationException {
        replace(fb, offset, 0, text, attr);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text,
                        AttributeSet attrs) throws BadLocationException {
        final String current = fb.getDocument().getText(0, fb.getDocument().getLength());
        final String inserted;
        inserted = Objects.requireNonNullElse(text, "");
        final String result = current.substring(0, offset) + inserted
                + current.substring(offset + length);

        if (PRICE_PATTERN.matcher(result).matches()) {
            super.replace(fb, offset, length, text, attrs);
        }
    }
}
