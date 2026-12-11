
package org.stribog.model.example;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.attention.CausalMask;

public class CausalMaskExample {

    public static void main(String[] args) {

        int sequenceLength = 4;

        INDArray mask = CausalMask.create(sequenceLength);

        System.out.println("Causal attention mask:");
        System.out.println(mask);

        if (mask.size(0) != sequenceLength
                || mask.size(1) != sequenceLength) {
            throw new IllegalStateException(
                    "Invalid mask dimensions"
            );
        }

        for (int i = 0; i < sequenceLength; i++) {
            for (int j = 0; j < sequenceLength; j++) {

                double value = mask.getDouble(i, j);

                if (j <= i && value != 0.0) {
                    throw new IllegalStateException(
                            "Allowed attention position is masked"
                    );
                }

                if (j > i && !Double.isInfinite(value)) {
                    throw new IllegalStateException(
                            "Future position is not masked"
                    );
                }
            }
        }

        System.out.println("All causal mask tests passed!");
    }
}
