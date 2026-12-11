
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.transformer.TransformerBlock;


public class TransformerBlockExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        TransformerBlock block =
                new TransformerBlock(config);

        INDArray input = Nd4j.randn(
                2,
                4,
                config.getEmbeddingDimension()
        );

        INDArray output = block.forward(input);

        System.out.println("Input shape: "
                + java.util.Arrays.toString(input.shape()));

        System.out.println("Output shape: "
                + java.util.Arrays.toString(output.shape()));

        System.out.println("Expected shape: [2, 4, 256]");

        if (output.size(0) != 2
                || output.size(1) != 4
                || output.size(2) != 256) {

            throw new IllegalStateException(
                    "Unexpected transformer block output"
            );
        }

        // Check every element for NaN or infinity.
        for (long i = 0; i < output.length(); i++) {
            double value = output.getDouble(i);

            if (!Double.isFinite(value)) {
                throw new IllegalStateException(
                        "Output contains NaN or infinite values at index " + i
                );
            }
        }

        System.out.println("Output norm: "
                + output.norm2Number().doubleValue());

        System.out.println(
                "All transformer block tests passed!"
        );
    }
}
