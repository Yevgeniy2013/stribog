
package org.stribog.data.cleaner;

import java.util.regex.Pattern;

public class DefaultTextCleaner implements TextCleaner {

    private static final Pattern HTML_TAGS =
            Pattern.compile("<[^>]+>");

    private static final Pattern WHITESPACE =
            Pattern.compile("\\s+");

    private final CleaningConfig config;

    public DefaultTextCleaner(CleaningConfig config) {
        this.config = config;
    }

    @Override
    public String clean(String text) {
        if (text == null) {
            return "";
        }

        String result = text;

        if (config.removeHtmlTags()) {
            result = HTML_TAGS.matcher(result).replaceAll(" ");
        }

        if (config.normalizeWhitespace()) {
            result = WHITESPACE.matcher(result).replaceAll(" ");
        }

        return result.strip();
    }

    @Override
    public boolean isValid(String text) {
        if (text == null) {
            return false;
        }

        if (config.removeEmptyDocuments() && text.isBlank()) {
            return false;
        }

        return text.codePointCount(0, text.length())
                >= config.minimumCharacters();
    }
}
