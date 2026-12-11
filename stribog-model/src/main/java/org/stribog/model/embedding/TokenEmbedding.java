
package org.stribog.model.embedding;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.stribog.model.config.ModelConfig;

public class TokenEmbedding {

    private final int vocabularySize;
    private final int embeddingDimension;

    private final INDArray weights;

    public TokenEmbedding(ModelConfig config) {

        if (config == null) {
            throw new IllegalArgumentException(
                    "ModelConfig cannot be null");
        }

        this.vocabularySize = config.getVocabularySize();
        this.embeddingDimension = config.getEmbeddingDimension();

        /*
         * Initialize embeddings using a normal distribution.
         *
         * Mean = 0
         * Standard deviation = 0.02
         *
         * This is a common initialization scale
         * for GPT-style language models.
         */
        this.weights = Nd4j.randn(
                DataType.FLOAT,
                vocabularySize,
                embeddingDimension
        ).muli(0.02);
    }

    /**
     * Converts a batch of token IDs into embedding vectors.
     *
     * Input shape:
     *     [batchSize, sequenceLength]
     *
     * Output shape:
     *     [batchSize, sequenceLength, embeddingDimension]
     */
    public INDArray forward(int[][] tokenIds) {

        if (tokenIds == null || tokenIds.length == 0) {
            throw new IllegalArgumentException(
                    "Token batch cannot be empty");
        }

        int batchSize = tokenIds.length;
        int sequenceLength = tokenIds[0].length;

        if (sequenceLength == 0) {
            throw new IllegalArgumentException(
                    "Sequence cannot be empty");
        }

        // Allocate output:
        // [batchSize * sequenceLength, embeddingDimension]
        INDArray output = Nd4j.zeros(
                DataType.FLOAT,
                batchSize * sequenceLength,
                embeddingDimension
        );

        int outputRow = 0;

        for (int batch = 0; batch < batchSize; batch++) {

            if (tokenIds[batch] == null ||
                    tokenIds[batch].length != sequenceLength) {

                throw new IllegalArgumentException(
                        "All sequences must have equal length");
            }

            for (int position = 0;
                 position < sequenceLength;
                 position++) {

                int tokenId = tokenIds[batch][position];

                validateTokenId(tokenId);

                // Select the embedding vector for this token.
                INDArray embedding = weights.getRow(tokenId);

                // Copy it into the output matrix.
                output.putRow(outputRow++, embedding);
            }
        }

        // Restore the three-dimensional shape.
        return output.reshape(
                batchSize,
                sequenceLength,
                embeddingDimension
        );
    }

    private void validateTokenId(int tokenId) {

        if (tokenId < 0 || tokenId >= vocabularySize) {
            throw new IllegalArgumentException(
                    "Invalid token ID: " + tokenId +
                            ", vocabulary size: " + vocabularySize
            );
        }
    }

    /**
     * Returns the embedding matrix.
     *
     * This reference is mutable because the training algorithm
     * will eventually need to update embedding parameters.
     */
    public INDArray getWeights() {
        return weights;
    }

    public int getVocabularySize() {
        return vocabularySize;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }
}
