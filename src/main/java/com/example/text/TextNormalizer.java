package com.example.text;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Shared text normalization used for both CVs and job text.
 *
 * <p>The output is lower-case, accent-free, punctuation-free and uses single
 * spaces. Keeping both sides on this exact representation makes skill
 * matching deterministic and accent-insensitive.</p>
 */
public final class TextNormalizer {

    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private TextNormalizer() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String text = Normalizer.normalize(raw, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);

        text = text.replace("asp.net", " aspnet ")
                .replace("c++", " cpp ")
                .replace("c#", " csharp ")
                .replace(".net", " dotnet ");

        text = NON_ALPHANUMERIC.matcher(text).replaceAll(" ");
        return WHITESPACE.matcher(text).replaceAll(" ").trim();
    }
}
