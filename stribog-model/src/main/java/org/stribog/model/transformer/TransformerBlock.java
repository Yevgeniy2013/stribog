
package org.stribog.model.transformer;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.attention.MultiHeadAttention;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.layer.FeedForwardNetwork;
import org.stribog.model.layer.LayerNormalization;

public class TransformerBlock {

    private final MultiHeadAttention attention;
    private final FeedForwardNetwork feedForward;

    private final LayerNormalization attentionNorm;
    private final LayerNormalization feedForwardNorm;

    public TransformerBlock(ModelConfig config) {

        this.attention = new MultiHeadAttention(config);

        this.feedForward = new FeedForwardNetwork(config);

        this.attentionNorm = new LayerNormalization(
                config.getEmbeddingDimension()
        );

        this.feedForwardNorm = new LayerNormalization(
                config.getEmbeddingDimension()
        );
    }

    public INDArray forward(INDArray input) {

        // First sublayer: Pre-LayerNorm Self-Attention.

        INDArray normalizedInput =
                attentionNorm.forward(input);

        INDArray attentionOutput =
                attention.forward(normalizedInput);

        // First residual connection.
        INDArray residualOutput =
                input.add(attentionOutput);

        // Second sublayer: Pre-LayerNorm Feed-Forward Network.

        INDArray normalizedResidual =
                feedForwardNorm.forward(residualOutput);

        INDArray feedForwardOutput =
                feedForward.forward(normalizedResidual);

        // Second residual connection.
        return residualOutput.add(feedForwardOutput);
    }

    public MultiHeadAttention getAttention() {
        return attention;
    }

    public FeedForwardNetwork getFeedForward() {
        return feedForward;
    }

    public LayerNormalization getAttentionNorm() {
        return attentionNorm;
    }

    public LayerNormalization getFeedForwardNorm() {
        return feedForwardNorm;
    }
}
