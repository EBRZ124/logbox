package com.logbox.logbox.storage;

/**
 * Works out what kind of image a file really is from its first bytes, instead of trusting the file name
 * or the content type the browser sent (both can be faked).
 */
public final class ImageTypes {

    private ImageTypes() {
    }

    /** Returns "jpg", "png" or "webp", or null if the bytes are none of those. */
    public static String extensionFor(byte[] head) {
        if (head == null) {
            return null;
        }
        if (head.length >= 3 && b(head, 0) == 0xFF && b(head, 1) == 0xD8 && b(head, 2) == 0xFF) {
            return "jpg";
        }
        if (head.length >= 8 && b(head, 0) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G'
                && b(head, 4) == 0x0D && b(head, 5) == 0x0A && b(head, 6) == 0x1A && b(head, 7) == 0x0A) {
            return "png";
        }
        if (head.length >= 12 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
            return "webp";
        }
        return null;
    }

    private static int b(byte[] bytes, int index) {
        return bytes[index] & 0xFF;
    }
}
