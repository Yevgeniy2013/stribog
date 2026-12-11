
package org.stribog.model.embedding;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;

public class TokenAndPositionEmbedding {

    private final TokenEmbedding tokenEmbedding;
    private final PositionalEmbedding positionalEmbedding;

    public TokenAndPositionEmbedding(ModelConfig config) {
        this.tokenEmbedding = new TokenEmbedding(config);
        this.positionalEmbedding = new PositionalEmbedding(config);
    }

    public INDArray forward(int[][] tokenIds) {

        // Token embeddings:
        // [batchSize, sequenceLength, embeddingDimension]
        INDArray tokenVectors = tokenEmbedding.forward(tokenIds);

        int sequenceLength = tokenIds[0].length;

        // Positional embeddings:
        // [1, sequenceLength, embeddingDimension]
        INDArray positionVectors =
                positionalEmbedding.forward(sequenceLength);

        // Broadcasting adds the same positional vectors
        // to every sequence in the batch.
        return tokenVectors.add(positionVectors);
    }

    public TokenEmbedding getTokenEmbedding() {
        return tokenEmbedding;
    }

    public PositionalEmbedding getPositionalEmbedding() {
        return positionalEmbedding;
    }

    public INDArray getTokenEmbeddingWeights() {
        return tokenEmbedding.getWeights();
    }
}
