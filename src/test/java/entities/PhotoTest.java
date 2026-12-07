package entities;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class PhotoTest {
    @Test
    void callersCannotMutatePhotoBytes() {
        final byte[] input = {1, 2, 3};
        final Photo photo = new Photo(input);
        input[0] = 4;

        final byte[] output = photo.getEncodedContent();
        output[1] = 5;

        assertArrayEquals(new byte[] {1, 2, 3}, photo.getEncodedContent());
    }
}
