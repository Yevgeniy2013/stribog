
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.embedding.TokenAndPositionEmbedding;
import org.stribog.model.head.LanguageModelHead;

public class LanguageModelHeadExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        // Create token embeddings.
        TokenAndPositionEmbedding embedding =
                new TokenAndPositionEmbedding(config);

        // Obtain the shared token embedding matrix.
        INDArray tokenWeights =
                embedding.getTokenEmbeddingWeights();

        // Create language model head.
        LanguageModelHead head =
                new LanguageModelHead(config, tokenWeights);

        // Simulate Transformer output.
        INDArray transformerOutput = Nd4j.randn(
                2,
                4,
                config.getEmbeddingDimension()
        );

        // Calculate vocabulary logits.
        INDArray logits = head.forward(transformerOutput);

        System.out.println("Vocabulary size: "
                + config.getVocabularySize());

        System.out.println("Embedding dimension: "
                + config.getEmbeddingDimension());

        System.out.println("Weight tying enabled: "
                + config.isTieWordEmbeddings());

        System.out.println("Input shape: "
                + java.util.Arrays.toString(transformerOutput.shape()));

        System.out.println("Logits shape: "
                + java.util.Arrays.toString(logits.shape()));

        System.out.println("Expected shape: [2, 4, 16000]");

        if (logits.size(0) != 2
                || logits.size(1) != 4
                || logits.size(2) != config.getVocabularySize()) {

            throw new IllegalStateException(
                    "Unexpected logits shape"
            );
        }

        // Verify that the exact same matrix is being used.
        if (head.getWeights() != tokenWeights) {
            throw new IllegalStateException(
                    "Weight tying failed: matrices are not the same object"
            );
        }

        for (long i = 0; i < logits.length(); i++) {
            if (!Double.isFinite(logits.getDouble(i))) {
                throw new IllegalStateException(
                        "Logits contain NaN or infinity"
                );
            }
        }

        System.out.println("First token, first vocabulary logit: "
                + logits.getDouble(0, 0, 0));

        System.out.println(
                "All language model head tests passed!"
        );
    }
}
