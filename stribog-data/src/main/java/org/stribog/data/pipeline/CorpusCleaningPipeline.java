
package org.stribog.data.pipeline;

import org.stribog.data.cleaner.TextCleaner;
import org.stribog.data.model.*;
import org.stribog.data.reader.CorpusReader;
import org.stribog.data.writer.CorpusWriter;

import java.io.IOException;
import java.nio.file.Path;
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

        long[] stats = new long[5];

        Set<String> hashes = new HashSet<>();

        try (CorpusWriter writer = new CorpusWriter(output)) {

            reader.read(input, source, document -> {
                stats[0]++;
                stats[3] += document.text().length();

                String cleaned = cleaner.clean(document.text());

                if (!cleaner.isValid(cleaned)) {
                    stats[2]++;
                    return;
                }

                String hash = Integer.toHexString(cleaned.hashCode());

                if (!hashes.add(hash)) {
                    stats[3]++;
                    return;
                }

                try {
                    writer.write(document.withText(cleaned));
                    stats[1]++;
                    stats[4] += cleaned.length();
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
                stats[3] + stats[4] - stats[4], // replaced below
                stats[4]
        );
    }
}
