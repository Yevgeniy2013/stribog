
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.layer.FeedForwardNetwork;

public class FeedForwardNetworkExample {

    public static void main(String[] args) {

        ModelConfig config = ModelConfig.defaultConfig();

        FeedForwardNetwork network =
                new FeedForwardNetwork(config);

        INDArray input = org.nd4j.linalg.factory.Nd4j.randn(
                2, 4, config.getEmbeddingDimension()
        );

        INDArray output = network.forward(input);

        System.out.println("Input shape: "
                + java.util.Arrays.toString(input.shape()));

        System.out.println("First weights shape: "
                + java.util.Arrays.toString(
                network.getFirstWeights().shape()
        ));

        System.out.println("Second weights shape: "
                + java.util.Arrays.toString(
                network.getSecondWeights().shape()
        ));

        System.out.println("Output shape: "
                + java.util.Arrays.toString(output.shape()));

        System.out.println("Expected shape: [2, 4, 256]");

        if (output.size(0) != 2
                || output.size(1) != 4
                || output.size(2) != 256) {

            throw new IllegalStateException(
                    "Unexpected FFN output shape"
            );
        }

        System.out.println("All feed-forward tests passed!");
    }
}
