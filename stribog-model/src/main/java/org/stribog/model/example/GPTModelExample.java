
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.gpt.GPTModel;

public class GPTModelExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        GPTModel model = new GPTModel(config);

        // Two sequences, four tokens each.
        int[][] tokenIds = {
                {10, 25, 100, 250},
                {15, 35, 150, 300}
        };

        // Execute the complete GPT model.
        INDArray logits = model.forward(tokenIds);

        System.out.println("==================================");
        System.out.println("       STRIBOG GPT TEST");
        System.out.println("==================================");

        System.out.println("Vocabulary size: "
                + config.getVocabularySize());

        System.out.println("Context length: "
                + config.getContextLength());

        System.out.println("Embedding dimension: "
                + config.getEmbeddingDimension());

        System.out.println("Transformer layers: "
                + config.getNumberOfLayers());

        System.out.println("Attention heads: "
                + config.getNumberOfHeads());

        System.out.println("Weight tying: "
                + config.isTieWordEmbeddings());

        System.out.println("----------------------------------");

        System.out.println("Input shape: "
                + java.util.Arrays.toString(
                new long[]{
                        tokenIds.length,
                        tokenIds[0].length
                }
        ));

        System.out.println("Output logits shape: "
                + java.util.Arrays.toString(logits.shape()));

        System.out.println("Expected shape: [2, 4, 16000]");

        if (logits.size(0) != 2
                || logits.size(1) != 4
                || logits.size(2) != config.getVocabularySize()) {

            throw new IllegalStateException(
                    "Unexpected GPT output shape"
            );
        }

        // Check for NaN and infinity.
        for (long i = 0; i < logits.length(); i++) {

            if (!Double.isFinite(logits.getDouble(i))) {
                throw new IllegalStateException(
                        "GPT output contains NaN or infinity"
                );
            }
        }

        System.out.println("First logit: "
                + logits.getDouble(0, 0, 0));

        System.out.println("Output norm: "
                + logits.norm2Number().doubleValue());

        // Verify that the output head shares the embedding matrix.
        if (model.getLanguageModelHead().getWeights()
                != model.getTransformer()
                .getEmbedding()
                .getTokenEmbeddingWeights()) {

            throw new IllegalStateException(
                    "GPT weight tying verification failed"
            );
        }

        System.out.println("----------------------------------");
        System.out.println("All GPT model tests passed!");
    }
}
