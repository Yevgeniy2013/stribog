
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.embedding.TokenAndPositionEmbedding;

public class TokenAndPositionEmbeddingExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        TokenAndPositionEmbedding embedding =
                new TokenAndPositionEmbedding(config);

        int[][] tokenIds = {
                {8365, 5430, 468, 10374},
                {5711, 2501, 310, 8189}
        };

        INDArray output = embedding.forward(tokenIds);

        System.out.println("Output shape: "
                + java.util.Arrays.toString(output.shape()));

        System.out.println("Expected shape: [2, 4, 256]");

        System.out.println("Positional embedding parameters: "
                + embedding.getPositionalEmbedding()
                .getWeights().length());

        if (output.size(0) != 2
                || output.size(1) != 4
                || output.size(2) != 256) {
            throw new IllegalStateException(
                    "Unexpected embedding output shape"
            );
        }

        System.out.println("First token representation:");
        System.out.println(output.get(
                org.nd4j.linalg.indexing.NDArrayIndex.point(0),
                org.nd4j.linalg.indexing.NDArrayIndex.point(0),
                org.nd4j.linalg.indexing.NDArrayIndex.interval(0, 10)
        ));

        System.out.println("All embedding tests passed!");
    }
}
