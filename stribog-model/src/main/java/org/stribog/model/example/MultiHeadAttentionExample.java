
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.attention.MultiHeadAttention;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.embedding.TokenAndPositionEmbedding;

public class MultiHeadAttentionExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        // Create input embeddings.
        TokenAndPositionEmbedding embedding =
                new TokenAndPositionEmbedding(config);

        int[][] tokenIds = {
                {8365, 5430, 468, 10374},
                {5711, 2501, 310, 8189}
        };

        INDArray input = embedding.forward(tokenIds);

        System.out.println("Input shape: "
                + java.util.Arrays.toString(input.shape()));

        // Create multi-head attention.
        MultiHeadAttention attention =
                new MultiHeadAttention(config);

        // Forward pass.
        INDArray output = attention.forward(input);

        System.out.println("Number of heads: "
                + attention.getNumberOfHeads());

        System.out.println("Output projection shape: "
                + java.util.Arrays.toString(
                attention.getOutputWeights().shape()
        ));

        System.out.println("Final output shape: "
                + java.util.Arrays.toString(output.shape()));

        System.out.println("Expected shape: [2, 4, 256]");

        // Validate output dimensions.
        if (output.size(0) != 2
                || output.size(1) != 4
                || output.size(2) != 256) {

            throw new IllegalStateException(
                    "Unexpected multi-head attention output shape"
            );
        }

        // Validate number and dimensions of heads.
        if (attention.getHeads().size() != 8) {
            throw new IllegalStateException(
                    "Expected exactly 8 attention heads"
            );
        }

        for (int i = 0; i < attention.getHeads().size(); i++) {

            int headDimension =
                    attention.getHeads().get(i).getHeadDimension();

            if (headDimension != 32) {
                throw new IllegalStateException(
                        "Unexpected head dimension at head " + i
                );
            }
        }

        System.out.println("All multi-head attention tests passed!");
    }
}
