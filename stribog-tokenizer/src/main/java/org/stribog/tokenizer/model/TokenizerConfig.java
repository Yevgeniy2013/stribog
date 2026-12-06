package org.stribog.tokenizer.model;

public record TokenizerConfig(
        int vocabularySize,
        boolean addSpecialTokens
) {
    public static TokenizerConfig defaults() {
        return new TokenizerConfig(16_000, true);
    }

    public TokenizerConfig {
        if (vocabularySize <= 260) {
            throw new IllegalArgumentException(
                    "Vocabulary size must be greater than 260"
            );
        }
    }
}