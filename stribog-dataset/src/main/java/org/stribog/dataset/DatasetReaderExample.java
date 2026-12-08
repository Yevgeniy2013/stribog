
package org.stribog.dataset;

import java.nio.file.Path;
import java.util.Arrays;

public class DatasetReaderExample {

    private static final int VOCABULARY_SIZE = 16_000;
    private static final int CONTEXT_LENGTH = 256;

    public static void main(String[] args) throws Exception {

        Path dataset = Path.of(
                args.length > 0
                        ? args[0]
                        : "datasets/ukrainian-v1/train.bin");

        try (TokenDatasetReader reader =
                     new TokenDatasetReader(dataset, VOCABULARY_SIZE)) {

            System.out.println("Dataset: " + reader.getFile());
            System.out.println("Tokens: " + reader.getTokenCount());

            int[] tokens = reader.readTokens(CONTEXT_LENGTH);

            System.out.println("First sequence:");
            System.out.println(Arrays.toString(tokens));


            int[] tokens2 = reader.readTokens(CONTEXT_LENGTH);

            System.out.println("Second sequence:");
            System.out.println(Arrays.toString(tokens2));

            System.out.println("Tokens read: " + reader.getPosition());
        }
    }
}
