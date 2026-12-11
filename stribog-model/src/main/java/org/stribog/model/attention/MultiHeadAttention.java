
package org.stribog.model.attention;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.stribog.model.config.ModelConfig;

import java.util.ArrayList;
import java.util.List;

public class MultiHeadAttention {

    private final int numberOfHeads;
    private final int embeddingDimension;

    private final List<SingleHeadAttention> heads;

    private final INDArray outputWeights;

    public MultiHeadAttention(ModelConfig config) {

        this.numberOfHeads = config.getNumberOfHeads();
        this.embeddingDimension = config.getEmbeddingDimension();

        this.heads = new ArrayList<>();

        // Create independent attention heads.
        for (int i = 0; i < numberOfHeads; i++) {
            heads.add(new SingleHeadAttention(config));
        }

        // Projects concatenated heads back to embedding dimension.
        this.outputWeights = Nd4j.randn(
                DataType.FLOAT,
                embeddingDimension,
                embeddingDimension
        ).muli(0.02);
    }


    public INDArray forward(INDArray input) {

        int batchSize = (int) input.size(0);
        int sequenceLength = (int) input.size(1);

        // Calculate output of every attention head.
        List<INDArray> headOutputs = new ArrayList<>();

        for (SingleHeadAttention head : heads) {
            headOutputs.add(head.forward(input));
        }

        // Concatenate along embedding dimension.
        // [batch, sequence, 256]
        INDArray concatenated = Nd4j.concat(
                2,
                headOutputs.toArray(new INDArray[0])
        );

        // Flatten batch and sequence dimensions.
        // [batch * sequence, 256]
        INDArray flattened = concatenated.reshape(
                batchSize * sequenceLength,
                embeddingDimension
        );

        // Apply output projection.
        // [batch * sequence, 256]
        INDArray projected = flattened.mmul(outputWeights);

        // Restore original dimensions.
        // [batch, sequence, 256]
        return projected.reshape(
                batchSize,
                sequenceLength,
                embeddingDimension
        );
    }


    public List<SingleHeadAttention> getHeads() {
        return List.copyOf(heads);
    }

    public INDArray getOutputWeights() {
        return outputWeights;
    }

    public int getNumberOfHeads() {
        return numberOfHeads;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }
}
