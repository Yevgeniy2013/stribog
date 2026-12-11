
package org.stribog.model.embedding;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.stribog.model.config.ModelConfig;

public class PositionalEmbedding {

    private final int contextLength;
    private final int embeddingDimension;

    private final INDArray weights;

    public PositionalEmbedding(ModelConfig config) {
        this.contextLength = config.getContextLength();
        this.embeddingDimension = config.getEmbeddingDimension();

        this.weights = Nd4j.randn(
                DataType.FLOAT,
                contextLength,
                embeddingDimension
        ).muli(0.02);
    }

    public INDArray forward(int sequenceLength) {

        if (sequenceLength <= 0) {
            throw new IllegalArgumentException(
                    "Sequence length must be positive"
            );
        }

        if (sequenceLength > contextLength) {
            throw new IllegalArgumentException(
                    "Sequence length exceeds context length: "
                            + sequenceLength
            );
        }

        // Select the positional vectors for positions
        // 0 through sequenceLength - 1.
        INDArray positions = weights.getRows(
                java.util.stream.IntStream.range(0, sequenceLength)
                        .toArray()
        );

        // Shape: [1, sequenceLength, embeddingDimension]
        return positions.reshape(
                1,
                sequenceLength,
                embeddingDimension
        );
    }

    public INDArray getWeights() {
        return weights;
    }

    public int getContextLength() {
        return contextLength;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }
}
