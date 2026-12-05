
package org.stribog.data.writer;

import org.stribog.data.model.CorpusDocument;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class CorpusWriter implements AutoCloseable {

    private final BufferedWriter writer;

    public CorpusWriter(Path output) throws IOException {
        Path parent = output.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        this.writer = Files.newBufferedWriter(
                output,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    public void write(CorpusDocument document) throws IOException {
        writer.write(document.text());
        writer.newLine();
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }
}
