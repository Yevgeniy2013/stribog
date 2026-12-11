
package org.stribog.model.head;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.stribog.model.config.ModelConfig;

public class LanguageModelHead {

    private final int vocabularySize;
    private final int embeddingDimension;

    private final INDArray weights;
    private final INDArray bias;

    public LanguageModelHead(
            ModelConfig config,
            INDArray tokenEmbeddingWeights
    ) {

        this.vocabularySize = config.getVocabularySize();
        this.embeddingDimension = config.getEmbeddingDimension();

        if (config.isTieWordEmbeddings()) {

            if (tokenEmbeddingWeights == null) {
                throw new IllegalArgumentException(
                        "Token embedding weights are required when weight tying is enabled"
                );
            }

            if (tokenEmbeddingWeights.size(0) != vocabularySize
                    || tokenEmbeddingWeights.size(1) != embeddingDimension) {
                throw new IllegalArgumentException(
                        "Token embedding weights have an unexpected shape"
                );
            }

            // Reuse the exact same INDArray. Do not create a copy.
            this.weights = tokenEmbeddingWeights;

        } else {

            this.weights = Nd4j.randn(
                    DataType.FLOAT,
                    vocabularySize,
                    embeddingDimension
            ).muli(0.02);
        }

        this.bias = Nd4j.zeros(
                DataType.FLOAT,
                1,
                vocabularySize
        );
    }

    public INDArray forward(INDArray input) {

        if (input.rank() != 3) {
            throw new IllegalArgumentException(
                    "Expected input shape [batch, sequence, embedding]"
            );
        }

        int batchSize = (int) input.size(0);
        int sequenceLength = (int) input.size(1);

        if (input.size(2) != embeddingDimension) {
            throw new IllegalArgumentException(
                    "Unexpected embedding dimension: " + input.size(2)
            );
        }

        // [B, T, D] -> [B*T, D]
        INDArray flattened = input.reshape(
                batchSize * sequenceLength,
                embeddingDimension
        );

        // [B*T, D] x [D, V] -> [B*T, V]
        INDArray logits = flattened.mmul(weights.transpose());

        // Add output bias.
        logits.addiRowVector(bias);

        // [B*T, V] -> [B, T, V]
        return logits.reshape(
                batchSize,
                sequenceLength,
                vocabularySize
        );
    }

    public INDArray getWeights() {
        return weights;
    }

    public INDArray getBias() {
        return bias;
    }

    public int getVocabularySize() {
        return vocabularySize;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }
}
