
package org.stribog.training.example;

import org.stribog.dataset.TokenDatasetReader;
import org.stribog.training.TrainingBatch;
import org.stribog.training.TrainingBatchGenerator;
import org.stribog.training.TrainingSampleGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TrainingDataExample {

    private static final int VOCABULARY_SIZE = 16_000;
    private static final int CONTEXT_LENGTH = 256;
    private static final int BATCH_SIZE = 32;
    private static final int STRIDE = 256;

    private static final int SAMPLES_TO_PRINT = 3;
    private static final int TOKENS_TO_PRINT = 12;

    public static void main(String[] args) throws IOException {

        Path datasetPath = resolveDatasetPath(args);

        System.out.println("==================================");
        System.out.println("       STRIBOG TRAINING TEST");
        System.out.println("==================================");

        System.out.println("Dataset: " + datasetPath);
        System.out.println("Vocabulary size: " + VOCABULARY_SIZE);
        System.out.println("Context length: " + CONTEXT_LENGTH);
        System.out.println("Batch size: " + BATCH_SIZE);
        System.out.println("Stride: " + STRIDE);

        TokenDatasetReader reader =
                new TokenDatasetReader(datasetPath, VOCABULARY_SIZE);

        System.out.println("Total tokens: " + reader.getTokenCount());

        long totalSamples = 0;
        long totalBatches = 0;

        int printedSamples = 0;

        Integer previousTargetLastToken = null;

        try (TrainingBatchGenerator batchGenerator =
                     new TrainingBatchGenerator(
                             new TrainingSampleGenerator(
                                     reader,
                                     CONTEXT_LENGTH,
                                     STRIDE
                             ),
                             BATCH_SIZE
                     )) {

            while (batchGenerator.hasNext()) {

                TrainingBatch batch = batchGenerator.nextBatch();

                int[][] inputs = batch.getInputs();
                int[][] targets = batch.getTargets();

                validateBatch(batch);

                for (int i = 0; i < batch.getBatchSize(); i++) {

                    validateShift(inputs[i], targets[i]);

                    // With stride == context length, the last target
                    // of one sample must equal the first input token
                    // of the next sample.
                    if (previousTargetLastToken != null &&
                            previousTargetLastToken != inputs[i][0]) {

                        throw new IllegalStateException(
                                "Token continuity error between samples"
                        );
                    }

                    previousTargetLastToken =
                            targets[i][CONTEXT_LENGTH - 1];

                    totalSamples++;

                    if (printedSamples < SAMPLES_TO_PRINT) {
                        printSample(
                                totalSamples,
                                inputs[i],
                                targets[i]
                        );

                        printedSamples++;
                    }
                }

                totalBatches++;
            }
        }

        System.out.println();
        System.out.println("==================================");
        System.out.println("          TEST RESULTS");
        System.out.println("==================================");

        System.out.println("Total batches: " + totalBatches);
        System.out.println("Total samples: " + totalSamples);

        System.out.println("Batch size: " + BATCH_SIZE);
        System.out.println("Context length: " + CONTEXT_LENGTH);

        System.out.println();
        System.out.println("All training data checks passed!");
    }

    private static void validateBatch(TrainingBatch batch) {

        if (batch.getContextLength() != CONTEXT_LENGTH) {
            throw new IllegalStateException(
                    "Unexpected context length: " +
                            batch.getContextLength()
            );
        }

        if (batch.getBatchSize() <= 0 ||
                batch.getBatchSize() > BATCH_SIZE) {

            throw new IllegalStateException(
                    "Invalid batch size: " + batch.getBatchSize()
            );
        }
    }

    private static void validateShift(
            int[] input,
            int[] target) {

        if (input.length != CONTEXT_LENGTH ||
                target.length != CONTEXT_LENGTH) {

            throw new IllegalStateException(
                    "Invalid sample dimensions"
            );
        }

        for (int i = 0; i < CONTEXT_LENGTH - 1; i++) {

            if (input[i + 1] != target[i]) {
                throw new IllegalStateException(
                        "Input/target shift error at position " + i
                );
            }
        }
    }

    private static void printSample(
            long sampleNumber,
            int[] input,
            int[] target) {

        System.out.println();
        System.out.println("Sample #" + sampleNumber);

        System.out.println("Input:  " +
                formatTokens(input, TOKENS_TO_PRINT));

        System.out.println("Target: " +
                formatTokens(target, TOKENS_TO_PRINT));

        System.out.println("Input length: " + input.length);
        System.out.println("Target length: " + target.length);
    }

    private static String formatTokens(int[] tokens, int limit) {

        StringBuilder result = new StringBuilder("[ ");

        int count = Math.min(tokens.length, limit);

        for (int i = 0; i < count; i++) {

            if (i > 0) {
                result.append(", ");
            }

            result.append(tokens[i]);
        }

        if (tokens.length > limit) {
            result.append(", ...");
        }

        result.append(" ]");

        return result.toString();
    }

    private static Path resolveDatasetPath(String[] args)
            throws IOException {

        if (args.length > 0) {
            Path path = Path.of(args[0]);

            if (!Files.isRegularFile(path)) {
                throw new IOException(
                        "Dataset file not found: " + path
                );
            }

            return path;
        }

        Path[] candidates = {
                Path.of("datasets", "ukrainian-v1", "train.bin"),
                Path.of("stribog-dataset", "datasets",
                        "ukrainian-v1", "train.bin")
        };

        for (Path candidate : candidates) {

            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }

        throw new IOException(
                "Cannot find train.bin. Pass its path as a program argument."
        );
    }
}
