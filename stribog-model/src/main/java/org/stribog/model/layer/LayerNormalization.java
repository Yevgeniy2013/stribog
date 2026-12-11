
package org.stribog.model.layer;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.ops.transforms.Transforms;


public class LayerNormalization {

    private final int embeddingDimension;

    private final double epsilon = 1e-5;

    private final INDArray gamma;
    private final INDArray beta;

    public LayerNormalization(int embeddingDimension) {

        if (embeddingDimension <= 0) {
            throw new IllegalArgumentException(
                    "Embedding dimension must be positive"
            );
        }

        this.embeddingDimension = embeddingDimension;

        this.gamma = Nd4j.ones(
                DataType.FLOAT,
                1,
                embeddingDimension
        );

        this.beta = Nd4j.zeros(
                DataType.FLOAT,
                1,
                embeddingDimension
        );
    }


    public INDArray forward(INDArray input) {

        if (input.rank() != 3) {
            throw new IllegalArgumentException(
                    "Expected input shape [batch, sequence, embedding]"
            );
        }

        if (input.size(2) != embeddingDimension) {
            throw new IllegalArgumentException(
                    "Unexpected embedding dimension"
            );
        }

        // Calculate mean across the embedding dimension.
        INDArray mean = input.mean(true, 2);

        // Center the input.
        INDArray centered = input.sub(mean);

        // Calculate variance across the embedding dimension.
        INDArray variance = centered.mul(centered).mean(true, 2);

        // Normalize.
        INDArray standardDeviation =
                Transforms.sqrt(variance.add(epsilon));

        INDArray normalized = centered.div(standardDeviation);

        // Reshape gamma and beta for 3D broadcasting.
        INDArray gamma3D = gamma.reshape(1, 1, embeddingDimension);
        INDArray beta3D = beta.reshape(1, 1, embeddingDimension);

        return normalized.mul(gamma3D).add(beta3D);
    }


    public INDArray getGamma() {
        return gamma;
    }

    public INDArray getBeta() {
        return beta;
    }
}
