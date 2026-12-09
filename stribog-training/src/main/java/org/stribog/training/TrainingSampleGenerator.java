
package org.stribog.training;

import org.stribog.dataset.TokenDatasetReader;

import java.io.IOException;

public class TrainingSampleGenerator implements AutoCloseable {

    private final TokenDatasetReader reader;
    private final int contextLength;
    private final int stride;

    private final int[] window;

    private boolean initialized;
    private boolean finished;

    public TrainingSampleGenerator(
            TokenDatasetReader reader,
            int contextLength,
            int stride) {

        if (reader == null) {
            throw new IllegalArgumentException("Reader cannot be null");
        }

        if (contextLength <= 0) {
            throw new IllegalArgumentException(
                    "Context length must be positive");
        }

        if (stride <= 0 || stride > contextLength) {
            throw new IllegalArgumentException(
                    "Stride must be between 1 and context length");
        }

        this.reader = reader;
        this.contextLength = contextLength;
        this.stride = stride;
        this.window = new int[contextLength + 1];
    }


    private boolean needsAdvance;

    public boolean hasNext() throws IOException {

        if (finished) {
            return false;
        }

        if (!initialized) {
            int[] tokens = reader.readTokens(window.length);

            if (tokens.length < window.length) {
                finished = true;
                return false;
            }

            System.arraycopy(tokens, 0, window, 0, window.length);
            initialized = true;

            return true;
        }

        if (needsAdvance) {
            advanceWindow();
            needsAdvance = false;
        }

        return !finished;
    }

    public TrainingSample nextSample() throws IOException {

        if (!hasNext()) {
            throw new java.util.NoSuchElementException(
                    "No more training samples");
        }

        int[] input = new int[contextLength];
        int[] target = new int[contextLength];

        System.arraycopy(window, 0, input, 0, contextLength);
        System.arraycopy(window, 1, target, 0, contextLength);

        needsAdvance = true;

        return new TrainingSample(input, target);
    }

    private void advanceWindow() throws IOException {

        int retainedTokens = window.length - stride;

        System.arraycopy(
                window, stride,
                window, 0,
                retainedTokens
        );

        int tokensToRead = stride;
        int totalRead = 0;

        while (totalRead < tokensToRead) {

            int[] tokens = reader.readTokens(tokensToRead - totalRead);

            if (tokens.length == 0) {
                break;
            }

            System.arraycopy(
                    tokens, 0,
                    window, retainedTokens + totalRead,
                    tokens.length
            );

            totalRead += tokens.length;
        }

        if (totalRead < tokensToRead) {
            finished = true;
        }
    }


    @Override
    public void close() throws IOException {
        reader.close();
    }
}
