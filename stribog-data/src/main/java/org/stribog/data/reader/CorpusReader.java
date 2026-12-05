
package org.stribog.data.reader;

import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;
import org.stribog.data.model.CorpusDocument;
import org.stribog.data.model.DatasetSource;
import org.stribog.data.model.DocumentMetadata;
import org.stribog.data.model.DocumentStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.function.Consumer;
import java.util.concurrent.atomic.AtomicLong;

public class CorpusReader {

    public void read(
            Path path,
            DatasetSource source,
            Consumer<CorpusDocument> consumer
    ) throws IOException {

        AtomicLong counter = new AtomicLong();

        try (InputStream fileStream = Files.newInputStream(path);
             InputStream inputStream = path.toString().endsWith(".bz2")
                     ? new BZip2CompressorInputStream(fileStream, true)
                     : fileStream;
             BufferedReader reader = new BufferedReader(
                     new java.io.InputStreamReader(
                             inputStream,
                             StandardCharsets.UTF_8
                     )
             )) {

            String line;

            while ((line = reader.readLine()) != null) {
                long id = counter.incrementAndGet();

                DocumentMetadata metadata = new DocumentMetadata(
                        path.getFileName() + "-" + id,
                        source,
                        path.getFileName().toString(),
                        Instant.now(),
                        null
                );

                consumer.accept(new CorpusDocument(
                        line,
                        metadata,
                        DocumentStatus.RAW
                ));
            }
        }
    }
}
