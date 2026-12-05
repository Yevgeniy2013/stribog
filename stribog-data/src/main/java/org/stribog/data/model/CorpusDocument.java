
package org.stribog.data.model;

public record CorpusDocument(
        String text,
        DocumentMetadata metadata,
        DocumentStatus status
) {

    public CorpusDocument withText(String cleanedText) {
        return new CorpusDocument(
                cleanedText,
                metadata,
                DocumentStatus.CLEANED
        );
    }

    public CorpusDocument withStatus(DocumentStatus newStatus) {
        return new CorpusDocument(text, metadata, newStatus);
    }
}
