
package org.stribog.data.model;

import java.time.Instant;

public record DocumentMetadata(
        String documentId,
        DatasetSource source,
        String originalFile,
        Instant processedAt,
        String contentHash
) {}
