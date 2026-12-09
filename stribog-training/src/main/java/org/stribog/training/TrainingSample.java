
package org.stribog.training;

public record TrainingSample(int[] input, int[] target) {

    public TrainingSample {
        if (input == null || target == null) {
            throw new IllegalArgumentException(
                    "Input and target cannot be null");
        }

        if (input.length == 0 || input.length != target.length) {
            throw new IllegalArgumentException(
                    "Input and target must have the same positive length");
        }

        // Keep the sample independent of the source arrays.
        input = input.clone();
        target = target.clone();
    }

    @Override
    public int[] input() {
        return input.clone();
    }

    @Override
    public int[] target() {
        return target.clone();
    }

    public int contextLength() {
        return input.length;
    }
}
