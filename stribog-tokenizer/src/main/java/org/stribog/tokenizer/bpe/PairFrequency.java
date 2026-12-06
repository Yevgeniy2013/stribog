package org.stribog.tokenizer.bpe;

public record PairFrequency(
        int leftTokenId,
        int rightTokenId,
        long frequency
) {}