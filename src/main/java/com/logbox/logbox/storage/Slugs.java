package com.logbox.logbox.storage;

import java.text.Normalizer;
import java.util.Locale;

public final class Slugs {

    private static final int MAX_LENGTH = 60;

    private Slugs() {
    }

    public static String slugify(String input) {
        if (input == null) {
            return "game";
        }
        String withoutAccents = Normalizer.normalize(input, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        String slug = withoutAccents.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.length() > MAX_LENGTH) {
            slug = slug.substring(0, MAX_LENGTH).replaceAll("-+$", "");
        }
        return slug.isEmpty() ? "game" : slug;
    }
}
