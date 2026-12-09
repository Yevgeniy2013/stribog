
package org.stribog.training;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TrainingBatchGenerator implements AutoCloseable {

    private final TrainingSampleGenerator sampleGenerator;
    private final int batchSize;

    public TrainingBatchGenerator(
            TrainingSampleGenerator sampleGenerator,
            int batchSize) {

        if (sampleGenerator == null) {
            throw new IllegalArgumentException(
                    "Sample generator cannot be null");
        }

        if (batchSize <= 0) {
            throw new IllegalArgumentException(
                    "Batch size must be positive");
        }

        this.sampleGenerator = sampleGenerator;
        this.batchSize = batchSize;
    }

    public boolean hasNext() throws IOException {
        return sampleGenerator.hasNext();
    }

    public TrainingBatch nextBatch() throws IOException {

        if (!hasNext()) {
            throw new java.util.NoSuchElementException(
                    "No more training batches");
        }

        List<TrainingSample> samples = new ArrayList<>(batchSize);

        while (samples.size() < batchSize &&
                sampleGenerator.hasNext()) {

            samples.add(sampleGenerator.nextSample());
        }

        int actualBatchSize = samples.size();
        int contextLength = samples.get(0).contextLength();

        int[][] inputs = new int[actualBatchSize][contextLength];
        int[][] targets = new int[actualBatchSize][contextLength];

        for (int i = 0; i < actualBatchSize; i++) {
            inputs[i] = samples.get(i).input();
            targets[i] = samples.get(i).target();
        }

        return new TrainingBatch(inputs, targets);
    }

    @Override
    public void close() throws IOException {
        sampleGenerator.close();
    }
}
