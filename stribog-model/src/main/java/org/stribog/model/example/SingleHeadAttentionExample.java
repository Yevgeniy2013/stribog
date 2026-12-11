
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.embedding.TokenAndPositionEmbedding;
import org.stribog.model.attention.SingleHeadAttention;

public class SingleHeadAttentionExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        // Step 1: Create token + positional embeddings.
        TokenAndPositionEmbedding embedding =
                new TokenAndPositionEmbedding(config);

        int[][] tokenIds = {
                {8365, 5430, 468, 10374},
                {5711, 2501, 310, 8189}
        };

        INDArray input = embedding.forward(tokenIds);

        System.out.println("Input shape: "
                + java.util.Arrays.toString(input.shape()));

        // Step 2: Create one attention head.
        SingleHeadAttention attention =
                new SingleHeadAttention(config);

        // Step 3: Calculate attention output.
        INDArray output = attention.forward(input);

        System.out.println("Attention output shape: "
                + java.util.Arrays.toString(output.shape()));

        System.out.println("Expected shape: [2, 4, 32]");

        if (output.size(0) != 2
                || output.size(1) != 4
                || output.size(2) != 32) {

            throw new IllegalStateException(
                    "Unexpected attention output dimensions"
            );
        }

        System.out.println("Query weights shape: "
                + java.util.Arrays.toString(
                attention.getQueryWeights().shape()
        ));

        System.out.println("Key weights shape: "
                + java.util.Arrays.toString(
                attention.getKeyWeights().shape()
        ));

        System.out.println("Value weights shape: "
                + java.util.Arrays.toString(
                attention.getValueWeights().shape()
        ));

        System.out.println("All single-head attention tests passed!");
    }
}
