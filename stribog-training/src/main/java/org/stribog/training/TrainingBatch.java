
package org.stribog.training;

public class TrainingBatch {

    private final int[][] inputs;
    private final int[][] targets;

    public TrainingBatch(int[][] inputs, int[][] targets) {

        if (inputs == null || targets == null ||
                inputs.length == 0 ||
                inputs.length != targets.length) {
            throw new IllegalArgumentException("Invalid batch data");
        }

        int contextLength = inputs[0].length;

        if (contextLength == 0) {
            throw new IllegalArgumentException("Empty sequences");
        }

        this.inputs = new int[inputs.length][];
        this.targets = new int[targets.length][];

        for (int i = 0; i < inputs.length; i++) {

            if (inputs[i] == null || targets[i] == null ||
                    inputs[i].length != contextLength ||
                    targets[i].length != contextLength) {
                throw new IllegalArgumentException(
                        "All sequences must have equal lengths");
            }

            this.inputs[i] = inputs[i].clone();
            this.targets[i] = targets[i].clone();
        }
    }

    public int[][] getInputs() {
        return deepCopy(inputs);
    }

    public int[][] getTargets() {
        return deepCopy(targets);
    }

    public int getBatchSize() {
        return inputs.length;
    }

    public int getContextLength() {
        return inputs[0].length;
    }

    private int[][] deepCopy(int[][] source) {
        int[][] copy = new int[source.length][];

        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }

        return copy;
    }
}
