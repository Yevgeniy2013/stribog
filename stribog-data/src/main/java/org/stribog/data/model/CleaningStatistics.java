
package org.stribog.data.model;

public record CleaningStatistics(
        long documentsRead,
        long documentsCleaned,
        long documentsRejected,
        long duplicateDocuments,
        long originalCharacters,
        long cleanedCharacters
) {
    public double compressionRatio() {
        if (originalCharacters == 0) {
            return 0.0;
        }

        return (double) cleanedCharacters / originalCharacters;
    }
}
