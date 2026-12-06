package org.stribog.tokenizer.api;

public interface Tokenizer {

    int[] encode(String text);

    String decode(int[] tokenIds);

    int getVocabularySize();
}