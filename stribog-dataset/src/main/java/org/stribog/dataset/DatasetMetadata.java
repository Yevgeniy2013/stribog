package org.stribog.dataset;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class DatasetMetadata {

    public static void save(
            Path outputDirectory,
            DatasetConfig config,
            long[] documentCounts,
            long[] tokenCounts) throws IOException {

        Properties properties = new Properties();

        properties.setProperty("tokenizer", config.getTokenizerName());
        properties.setProperty("vocabulary.size",
                String.valueOf(config.getVocabularySize()));

        properties.setProperty("context.length",
                String.valueOf(config.getContextLength()));

        properties.setProperty("embedding.dimension",
                String.valueOf(config.getEmbeddingDimension()));

        properties.setProperty("eos.token.id",
                String.valueOf(config.getEosTokenId()));

        properties.setProperty("storage.format", "int32-little-endian");

        for (DatasetSplit split : DatasetSplit.values()) {
            int index = split.ordinal();

            properties.setProperty(
                    split.name().toLowerCase() + ".documents",
                    String.valueOf(documentCounts[index]));

            properties.setProperty(
                    split.name().toLowerCase() + ".tokens",
                    String.valueOf(tokenCounts[index]));
        }

        Path metadataPath = outputDirectory.resolve("dataset.properties");

        try (OutputStream output = Files.newOutputStream(metadataPath)) {
            properties.store(output, "Stribog dataset metadata");
        }
    }
}