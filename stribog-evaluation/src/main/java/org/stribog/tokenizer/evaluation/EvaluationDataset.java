package org.stribog.tokenizer.evaluation;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A named list of text documents to evaluate a tokenizer on. */
public final class EvaluationDataset {

    private final String name;
    private final List<String> documents;

    public EvaluationDataset(String name, List<String> documents) {
        this.name = name;
        this.documents = List.copyOf(documents);
    }

    public String name() {
        return name;
    }

    public List<String> documents() {
        return documents;
    }

    public int size() {
        return documents.size();
    }

    /**
     * Loads one document per line (blank lines skipped) and keeps a uniform
     * random sample of at most {@code maxDocuments} lines (reservoir sampling
     * with a fixed seed, so results are reproducible). The whole file is
     * streamed, so memory use is bounded by the sample size.
     */
    public static EvaluationDataset sampleFromFile(
            Path path, int maxDocuments, long seed) throws IOException {

        List<String> reservoir = new ArrayList<>(Math.min(maxDocuments, 1 << 20));
        Random random = new Random(seed);
        long seen = 0;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                seen++;
                if (reservoir.size() < maxDocuments) {
                    reservoir.add(line);
                } else {
                    long j = (long) (random.nextDouble() * seen);
                    if (j < maxDocuments) {
                        reservoir.set((int) j, line);
                    }
                }
            }
        }

        return new EvaluationDataset(path.getFileName().toString(), reservoir);
    }
}
