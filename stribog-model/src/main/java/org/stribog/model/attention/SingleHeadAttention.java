
package org.stribog.model.attention;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.indexing.NDArrayIndex;
import org.stribog.model.config.ModelConfig;
import org.nd4j.linalg.ops.transforms.Transforms;

public class SingleHeadAttention {

    private final int embeddingDimension;
    private final int headDimension;
    private final int contextLength;

    private final INDArray queryWeights;
    private final INDArray keyWeights;
    private final INDArray valueWeights;

    public SingleHeadAttention(ModelConfig config) {

        this.embeddingDimension = config.getEmbeddingDimension();
        this.headDimension = config.getHeadDimension();
        this.contextLength = config.getContextLength();

        // Each projection transforms 256 dimensions into 32.
        this.queryWeights = initializeWeights();
        this.keyWeights = initializeWeights();
        this.valueWeights = initializeWeights();
    }

    private INDArray initializeWeights() {

        return Nd4j.randn(
                DataType.FLOAT,
                embeddingDimension,
                headDimension
        ).muli(0.02);
    }

    public INDArray forward(INDArray input) {

        validateInput(input);

        int batchSize = (int) input.size(0);
        int sequenceLength = (int) input.size(1);

        INDArray output = Nd4j.zeros(
                DataType.FLOAT,
                batchSize,
                sequenceLength,
                headDimension
        );

        INDArray causalMask =
                CausalMask.create(sequenceLength);

        for (int b = 0; b < batchSize; b++) {

            // Extract one sequence from the batch.
            // Shape: [sequenceLength, embeddingDimension]
            INDArray x = input.get(
                    NDArrayIndex.point(b),
                    NDArrayIndex.all(),
                    NDArrayIndex.all()
            );

            // Project input into Query, Key and Value.
            // Each result: [sequenceLength, headDimension]
            INDArray query = x.mmul(queryWeights);
            INDArray key = x.mmul(keyWeights);
            INDArray value = x.mmul(valueWeights);

            // Calculate attention scores.
            // [sequenceLength, sequenceLength]
            INDArray scores = query.mmul(key.transpose());

            // Scale the scores.
            scores.divi(Math.sqrt(headDimension));

            // Prevent attention to future positions.
            scores.addi(causalMask);

            // Stable softmax:
            // exp(scores) / sum(exp(scores))
            //
            // The causal diagonal guarantees that every row
            // has at least one unmasked element.
            scores.subi(scores.max(1));

            scores = Transforms.exp(scores);

            INDArray rowSums = scores.sum(1);

            INDArray attentionWeights =
                    scores.divColumnVector(rowSums);

            // Weighted sum of Value vectors.
            // [sequenceLength, headDimension]
            INDArray headOutput =
                    attentionWeights.mmul(value);

            // Store this sequence's output in the batch tensor.
            output.put(
                    new org.nd4j.linalg.indexing.INDArrayIndex[]{
                            NDArrayIndex.point(b),
                            NDArrayIndex.all(),
                            NDArrayIndex.all()
                    },
                    headOutput
            );
        }

        return output;
    }

    private void validateInput(INDArray input) {

        if (input == null || input.rank() != 3) {
            throw new IllegalArgumentException(
                    "Input must have shape [batch, sequence, embedding]"
            );
        }

        if (input.size(0) <= 0 || input.size(1) <= 0) {
            throw new IllegalArgumentException(
                    "Batch size and sequence length must be positive"
            );
        }

        if (input.size(1) > contextLength) {
            throw new IllegalArgumentException(
                    "Sequence length exceeds context length"
            );
        }

        if (input.size(2) != embeddingDimension) {
            throw new IllegalArgumentException(
                    "Unexpected embedding dimension"
            );
        }
    }

    public INDArray getQueryWeights() {
        return queryWeights;
    }

    public INDArray getKeyWeights() {
        return keyWeights;
    }

    public INDArray getValueWeights() {
        return valueWeights;
    }

    public int getHeadDimension() {
        return headDimension;
    }
}
