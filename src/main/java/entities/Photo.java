package entities;

import java.util.Arrays;

/** An immutable photo payload that can be decoded by a presentation adapter. */
public final class Photo {
    private final byte[] encodedContent;

    /**
     * Creates a photo from its encoded bytes.
     *
     * @param encodedContent the encoded photo data
     */
    public Photo(byte[] encodedContent) {
        this.encodedContent = encodedContent.clone();
    }

    /**
     * Returns a copy of the encoded photo data.
     *
     * @return encoded photo bytes
     */
    public byte[] getEncodedContent() {
        return encodedContent.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Photo photo && Arrays.equals(encodedContent, photo.encodedContent);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(encodedContent);
    }
}
