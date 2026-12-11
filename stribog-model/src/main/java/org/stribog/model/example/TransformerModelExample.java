
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.transformer.TransformerModel;

public class TransformerModelExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        TransformerModel model = new TransformerModel(config);

        int[][] tokenIds = {
                {10, 25, 100, 250},
                {15, 35, 150, 300}
        };

        INDArray output = model.forward(tokenIds);

        System.out.println("Vocabulary size: "
                + config.getVocabularySize());

        System.out.println("Number of layers: "
                + config.getNumberOfLayers());

        System.out.println("Number of heads: "
                + config.getNumberOfHeads());

        System.out.println("Embedding dimension: "
                + config.getEmbeddingDimension());

        System.out.println("Input batch size: "
                + tokenIds.length);

        System.out.println("Input sequence length: "
                + tokenIds[0].length);

        System.out.println("Output shape: "
                + java.util.Arrays.toString(output.shape()));

        System.out.println("Expected shape: [2, 4, 256]");

        if (output.size(0) != 2
                || output.size(1) != 4
                || output.size(2) != 256) {

            throw new IllegalStateException(
                    "Unexpected TransformerModel output shape"
            );
        }

        for (long i = 0; i < output.length(); i++) {
            if (!Double.isFinite(output.getDouble(i))) {
                throw new IllegalStateException(
                        "Model output contains NaN or infinity"
                );
            }
        }

        System.out.println("Output norm: "
                + output.norm2Number().doubleValue());

        System.out.println(
                "All TransformerModel tests passed!"
        );
    }
}
