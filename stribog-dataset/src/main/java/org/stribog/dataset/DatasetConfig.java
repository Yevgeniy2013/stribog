package org.stribog.dataset;

public class DatasetConfig {

    private final String tokenizerName;
    private final int vocabularySize;
    private final int contextLength;
    private final int embeddingDimension;
    private final int eosTokenId;

    public DatasetConfig(
            String tokenizerName,
            int vocabularySize,
            int contextLength,
            int embeddingDimension,
            int eosTokenId) {

        if (vocabularySize <= 0 || contextLength <= 0 ||
                embeddingDimension <= 0) {
            throw new IllegalArgumentException("Invalid dataset configuration");
        }

        if (eosTokenId < 0 || eosTokenId >= vocabularySize) {
            throw new IllegalArgumentException("Invalid EOS token ID");
        }

        this.tokenizerName = tokenizerName;
        this.vocabularySize = vocabularySize;
        this.contextLength = contextLength;
        this.embeddingDimension = embeddingDimension;
        this.eosTokenId = eosTokenId;
    }

    public String getTokenizerName() {
        return tokenizerName;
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

    public int getEosTokenId() {
        return eosTokenId;
    }
}