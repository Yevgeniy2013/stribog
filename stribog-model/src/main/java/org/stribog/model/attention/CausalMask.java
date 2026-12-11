
package org.stribog.model.attention;

import org.nd4j.linalg.api.buffer.DataType;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;

public class CausalMask {

    private CausalMask() {
    }

    public static INDArray create(int sequenceLength) {

        if (sequenceLength <= 0) {
            throw new IllegalArgumentException(
                    "Sequence length must be positive"
            );
        }

        INDArray mask = Nd4j.zeros(
                DataType.FLOAT,
                sequenceLength,
                sequenceLength
        );

        for (int i = 0; i < sequenceLength; i++) {
            for (int j = i + 1; j < sequenceLength; j++) {

                mask.putScalar(
                        new int[]{i, j},
                        Double.NEGATIVE_INFINITY
                );
            }
        }

        return mask;
    }
}
