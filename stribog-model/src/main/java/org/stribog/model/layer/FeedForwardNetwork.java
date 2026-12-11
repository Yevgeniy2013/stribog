
package org.stribog.model.layer;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.stribog.model.config.ModelConfig;
import org.nd4j.linalg.ops.transforms.Transforms;


public class FeedForwardNetwork {

    private final int embeddingDimension;
    private final int feedForwardDimension;

    private final INDArray firstWeights;
    private final INDArray firstBias;

    private final INDArray secondWeights;
    private final INDArray secondBias;

    public FeedForwardNetwork(ModelConfig config) {

        this.embeddingDimension = config.getEmbeddingDimension();
        this.feedForwardDimension = config.getFeedForwardDimension();

        this.firstWeights = initializeWeights(
                embeddingDimension,
                feedForwardDimension
        );

        this.firstBias = Nd4j.zeros(
                DataType.FLOAT,
                1,
                feedForwardDimension
        );

        this.secondWeights = initializeWeights(
                feedForwardDimension,
                embeddingDimension
        );

        this.secondBias = Nd4j.zeros(
                DataType.FLOAT,
                1,
                embeddingDimension
        );
    }

    private INDArray initializeWeights(int input, int output) {

        return Nd4j.randn(
                DataType.FLOAT,
                input,
                output
        ).muli(0.02);
    }

    public INDArray forward(INDArray input) {

        if (input == null || input.rank() != 3) {
            throw new IllegalArgumentException(
                    "Input must have shape [batch, sequence, embedding]"
            );
        }

        if (input.size(0) <= 0 || input.size(1) <= 0
                || input.size(2) != embeddingDimension) {
            throw new IllegalArgumentException(
                    "Invalid input dimensions"
            );
        }

        int batchSize = (int) input.size(0);
        int sequenceLength = (int) input.size(1);

        // Flatten batch and sequence dimensions.
        INDArray flattened = input.reshape(
                batchSize * sequenceLength,
                embeddingDimension
        );

        // First linear transformation.
        INDArray hidden = flattened
                .mmul(firstWeights)
                .addi(firstBias);

        // GELU activation.
        hidden = gelu(hidden);

        // Second linear transformation.
        INDArray output = hidden
                .mmul(secondWeights)
                .addi(secondBias);

        // Restore original tensor dimensions.
        return output.reshape(
                batchSize,
                sequenceLength,
                embeddingDimension
        );
    }

    private INDArray gelu(INDArray input) {

        // GELU approximation:
        // 0.5 * x * (1 + tanh(sqrt(2/pi) * (x + 0.044715*x^3)))

        INDArray cubic = input.mul(input).mul(input);

        INDArray inner = input.add(
                cubic.mul(0.044715)
        );

        inner.muli(Math.sqrt(2.0 / Math.PI));

        INDArray tanh = Transforms.tanh(inner, false);

        return input.mul(
                tanh.add(1.0)
        ).muli(0.5);
    }

    public INDArray getFirstWeights() {
        return firstWeights;
    }

    public INDArray getSecondWeights() {
        return secondWeights;
    }
}
