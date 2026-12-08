package org.stribog.dataset;

import org.stribog.dataset.serialization.TokenFileWriter;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.EnumMap;
import java.util.Map;

public class DatasetBuilder {

    private final DatasetConfig config;
    private final TokenEncoder tokenizer;

    public DatasetBuilder(
            DatasetConfig config,
            TokenEncoder tokenizer) {

        this.config = config;
        this.tokenizer = tokenizer;
    }

    public void build(
            DocumentSource source,
            Path outputDirectory) throws IOException {

        Files.createDirectories(outputDirectory);

        Map<DatasetSplit, TokenFileWriter> writers =
                new EnumMap<>(DatasetSplit.class);

        long[] documentCounts = new long[3];
        long[] tokenCounts = new long[3];

        try {
            for (DatasetSplit split : DatasetSplit.values()) {
                Path file = outputDirectory.resolve(split.getFileName());

                writers.put(split, new TokenFileWriter(file));
            }

            for (TrainingDocument document : source) {

                DatasetSplit split = determineSplit(document.getId());

                int[] tokenIds = tokenizer.encode(document.getText());

                TokenFileWriter writer = writers.get(split);

                for (int tokenId : tokenIds) {
                    validateTokenId(tokenId);
                    writer.writeToken(tokenId);
                }

                writer.writeToken(config.getEosTokenId());

                documentCounts[split.ordinal()]++;
                tokenCounts[split.ordinal()] += tokenIds.length + 1L;
            }

        } finally {
            IOException failure = null;

            for (TokenFileWriter writer : writers.values()) {
                try {
                    writer.close();
                } catch (IOException e) {
                    if (failure == null) {
                        failure = e;
                    } else {
                        failure.addSuppressed(e);
                    }
                }
            }

            if (failure != null) {
                throw failure;
            }
        }

        DatasetMetadata.save(
                outputDirectory,
                config,
                documentCounts,
                tokenCounts);
    }

    private void validateTokenId(int tokenId) {

        if (tokenId < 0 || tokenId >= config.getVocabularySize()) {
            throw new IllegalArgumentException(
                    "Invalid token ID: " + tokenId);
        }
    }

    private DatasetSplit determineSplit(String documentId) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    documentId.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            int value = ByteBuffer.wrap(hash)
                    .order(ByteOrder.BIG_ENDIAN)
                    .getInt();

            int bucket = Math.floorMod(value, 100);

            if (bucket < 90) {
                return DatasetSplit.TRAIN;
            }

            if (bucket < 95) {
                return DatasetSplit.VALIDATION;
            }

            return DatasetSplit.TEST;

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}