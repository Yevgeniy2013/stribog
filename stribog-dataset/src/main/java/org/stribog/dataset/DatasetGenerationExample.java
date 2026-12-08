package org.stribog.dataset;

import org.stribog.tokenizer.bpe.BpeTokenizer;
import org.stribog.tokenizer.serialization.TokenizerSerializer;
import org.stribog.tokenizer.vocabulary.SpecialTokens;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Turns the cleaned corpus into numeric token sequences using the trained
 * space-prefix tokenizer.
 *
 * Usage: DatasetGenerationExample [tokenizerDir] [cleanedCorpus] [outputDir]
 * Defaults: data/tokenizer-space-prefix, data/processed/social-cleaned.txt,
 * datasets/ukrainian-v1. Relative paths are resolved against the project root
 * (the nearest parent directory containing a "data" folder).
 *
 * Output (outputDir): train.bin / validation.bin / test.bin (int32 little-endian
 * token ids, one EOS id after every document) and dataset.properties.
 */
public class DatasetGenerationExample {

    // Model hyperparameters recorded in dataset.properties; set these to match the model.
    private static final int CONTEXT_LENGTH = 256;
    private static final int EMBEDDING_DIMENSION = 256;

    public static void main(String[] args) throws IOException {

        Path root = findProjectRoot();

        Path tokenizerDir = root.resolve(args.length > 0 ? args[0] : "data/tokenizer-space-prefix");
        Path corpus = root.resolve(args.length > 1 ? args[1] : "data/processed/social-cleaned.txt");
        Path output = root.resolve(args.length > 2 ? args[2] : "datasets/ukrainian-v1");

        // 1. Load tokenizer (the pre-tokenizer it was trained with is restored automatically)
        BpeTokenizer tokenizer = TokenizerSerializer.load(tokenizerDir);
        System.out.println("Tokenizer: " + tokenizerDir.getFileName()
                + " (vocabulary " + tokenizer.getVocabularySize()
                + ", pre-tokenizer " + tokenizer.getPreTokenizer().name() + ")");

        // 2. Configure dataset
        DatasetConfig config = new DatasetConfig(
                tokenizerDir.getFileName().toString(),
                tokenizer.getVocabularySize(),
                CONTEXT_LENGTH,
                EMBEDDING_DIMENSION,
                SpecialTokens.EOS.id());

        // 3. Create builder
        DatasetBuilder builder = new DatasetBuilder(config, tokenizer::encode);

        // 4. Read cleaned documents
        DocumentSource source = new LineDocumentSource(corpus);

        // 5. Generate dataset
        System.out.println("Reading " + corpus);
        long start = System.nanoTime();
        builder.build(source, output);
        System.out.printf("Dataset written to %s in %.1f s%n",
                output, (System.nanoTime() - start) / 1e9);
    }

    private static Path findProjectRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.isDirectory(dir.resolve("data"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException(
                "Could not find a 'data' directory in or above " + Path.of("").toAbsolutePath());
    }
}
