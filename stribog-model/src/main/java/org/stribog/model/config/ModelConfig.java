
package org.stribog.model.config;

public class ModelConfig {

    private final int vocabularySize;
    private final int contextLength;
    private final int embeddingDimension;

    private final int numberOfLayers;
    private final int numberOfHeads;
    private final int feedForwardDimension;

    private final double dropout;
    private final boolean tieWordEmbeddings;

    public ModelConfig(
            int vocabularySize,
            int contextLength,
            int embeddingDimension,
            int numberOfLayers,
            int numberOfHeads,
            int feedForwardDimension,
            double dropout,
            boolean tieWordEmbeddings) {

        if (vocabularySize <= 0 ||
                contextLength <= 0 ||
                embeddingDimension <= 0 ||
                numberOfLayers <= 0 ||
                numberOfHeads <= 0 ||
                feedForwardDimension <= 0) {

            throw new IllegalArgumentException(
                    "Model dimensions must be positive");
        }

        if (embeddingDimension % numberOfHeads != 0) {
            throw new IllegalArgumentException(
                    "Embedding dimension must be divisible by number of heads");
        }

        if (dropout < 0.0 || dropout >= 1.0) {
            throw new IllegalArgumentException(
                    "Dropout must be in range [0, 1)");
        }

        this.vocabularySize = vocabularySize;
        this.contextLength = contextLength;
        this.embeddingDimension = embeddingDimension;

        this.numberOfLayers = numberOfLayers;
        this.numberOfHeads = numberOfHeads;
        this.feedForwardDimension = feedForwardDimension;

        this.dropout = dropout;
        this.tieWordEmbeddings = tieWordEmbeddings;
    }

    public static ModelConfig defaultConfig() {
        return new ModelConfig(
                16_000,
                256,
                256,
                6,
                8,
                1_024,
                0.1,
                true
        );
    }

    public int getVocabularySize() {
        return vocabularySize;
    }

    public int getContextLength() {
        return contextLength;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }

    public int getNumberOfLayers() {
        return numberOfLayers;
    }

    public int getNumberOfHeads() {
        return numberOfHeads;
    }

    public int getHeadDimension() {
        return embeddingDimension / numberOfHeads;
    }

    public int getFeedForwardDimension() {
        return feedForwardDimension;
    }

    public double getDropout() {
        return dropout;
    }

    public boolean isTieWordEmbeddings() {
        return tieWordEmbeddings;
    }
}
