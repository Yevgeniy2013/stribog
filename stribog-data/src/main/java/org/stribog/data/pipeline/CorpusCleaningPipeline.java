
package org.stribog.data.pipeline;

import org.stribog.data.cleaner.TextCleaner;
import org.stribog.data.model.*;
import org.stribog.data.reader.CorpusReader;
import org.stribog.data.writer.CorpusWriter;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.Set;

public class CorpusCleaningPipeline {

    private final CorpusReader reader;
    private final TextCleaner cleaner;

    public CorpusCleaningPipeline(
            CorpusReader reader,
            TextCleaner cleaner
    ) {
        this.reader = reader;
        this.cleaner = cleaner;
    }

    public CleaningStatistics process(
            Path input,
            Path output,
            DatasetSource source
    ) throws IOException {

        // Counters: read, cleaned, rejected, duplicates, originalChars, cleanedChars
        long[] stats = new long[6];

        Set<Long> hashes = new HashSet<>();
        MessageDigest digest = newDigest();

        try (CorpusWriter writer = new CorpusWriter(output)) {

            reader.read(input, source, document -> {
                stats[0]++;
                stats[4] += document.text().length();

                String cleaned = cleaner.clean(document.text());

                if (!cleaner.isValid(cleaned)) {
                    stats[2]++;
                    return;
                }

                if (!hashes.add(hash64(digest, cleaned))) {
                    stats[3]++;
                    return;
                }

                try {
                    writer.write(document.withText(cleaned));
                    stats[1]++;
                    stats[5] += cleaned.length();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        return new CleaningStatistics(
                stats[0],
                stats[1],
                stats[2],
                stats[3],
                stats[4],
                stats[5]
        );
    }

    private static MessageDigest newDigest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** First 64 bits of SHA-256: collisions are negligible at this corpus size. */
    private static long hash64(MessageDigest digest, String text) {
        digest.reset();
        byte[] h = digest.digest(text.getBytes(StandardCharsets.UTF_8));
        return ByteBuffer.wrap(h).getLong();
    }
}
