package org.stribog.tokenizer.evaluation;

/** A document together with its token ids (encoded once, shared by all metrics). */
public record EncodedDocument(String text, int[] tokenIds) {}
