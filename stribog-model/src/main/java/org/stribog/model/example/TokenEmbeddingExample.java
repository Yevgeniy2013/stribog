
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.embedding.TokenEmbedding;

public class TokenEmbeddingExample {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("    STRIBOG TOKEN EMBEDDING TEST");
        System.out.println("==================================");

        ModelConfig config = ModelConfig.defaultConfig();

        TokenEmbedding embedding = new TokenEmbedding(config);

        System.out.println("Vocabulary size: " +
                embedding.getVocabularySize());

        System.out.println("Embedding dimension: " +
                embedding.getEmbeddingDimension());

        System.out.println();

        // Two sequences, four tokens each.
        int[][] tokenIds = {
                {8365, 5430, 468, 10374},
                {5711, 2501, 310, 8189}
        };

        System.out.println("Input token IDs:");

        for (int[] sequence : tokenIds) {
            System.out.println(java.util.Arrays.toString(sequence));
        }

        // Convert token IDs into embedding vectors.
        INDArray result = embedding.forward(tokenIds);

        System.out.println();
        System.out.println("Embedding output:");
        System.out.println(result);

        System.out.println();
        System.out.println("Output shape: " +
                java.util.Arrays.toString(result.shape()));

        System.out.println("Expected shape: [2, 4, 256]");

        if (result.size(0) != 2 ||
                result.size(1) != 4 ||
                result.size(2) != 256) {

            throw new IllegalStateException(
                    "Unexpected embedding output shape");
        }

        // Inspect the embedding for the first token.
        INDArray firstEmbedding = result.get(
                org.nd4j.linalg.indexing.NDArrayIndex.point(0),
                org.nd4j.linalg.indexing.NDArrayIndex.point(0),
                org.nd4j.linalg.indexing.NDArrayIndex.all()
        );

        System.out.println();
        System.out.println("First token: " + tokenIds[0][0]);

        System.out.println("First embedding vector:");
        System.out.println(firstEmbedding);

        System.out.println();
        System.out.println("Embedding parameters: " +
                embedding.getWeights().length());

        System.out.println();
        System.out.println("All embedding tests passed!");
    }
}
