
package org.stribog.data.cleaner;

public record CleaningConfig(
        boolean normalizeWhitespace,
        boolean removeHtmlTags,
        boolean removeEmptyDocuments,
        int minimumCharacters
) {
    public static CleaningConfig defaults() {
        return new CleaningConfig(
                true,
                true,
                true,
                10
        );
    }
}
