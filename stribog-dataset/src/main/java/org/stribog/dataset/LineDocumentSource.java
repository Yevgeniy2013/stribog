package org.stribog.dataset;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Streams a cleaned corpus with one document per line (the output of the data
 * cleaning step). Blank lines are skipped. Document ids are "fileName-lineNumber",
 * so the train/validation/test split is stable for a given file. Each call to
 * {@link #iterator()} opens the file again, and the file is closed when the
 * iteration ends (or fails).
 */
public class LineDocumentSource implements DocumentSource {

    private final Path path;

    public LineDocumentSource(Path path) {
        this.path = path;
    }

    @Override
    public Iterator<TrainingDocument> iterator() {
        final BufferedReader reader;
        try {
            reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot open " + path, e);
        }

        return new Iterator<>() {
            private long lineNumber;
            private TrainingDocument next;
            private boolean finished;

            @Override
            public boolean hasNext() {
                if (next != null) {
                    return true;
                }
                if (finished) {
                    return false;
                }
                try {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        lineNumber++;
                        if (!line.isBlank()) {
                            next = new TrainingDocument(
                                    path.getFileName() + "-" + lineNumber, line);
                            return true;
                        }
                    }
                    close();
                    return false;
                } catch (IOException e) {
                    close();
                    throw new UncheckedIOException("Cannot read " + path, e);
                }
            }

            @Override
            public TrainingDocument next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                TrainingDocument result = next;
                next = null;
                return result;
            }

            private void close() {
                finished = true;
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // nothing useful to do while already finishing or failing
                }
            }
        };
    }
}
