package org.stribog.tokenizer.model;

public record MergeRule(
        int leftTokenId,
        int rightTokenId,
        int mergedTokenId,
        int rank
) {}