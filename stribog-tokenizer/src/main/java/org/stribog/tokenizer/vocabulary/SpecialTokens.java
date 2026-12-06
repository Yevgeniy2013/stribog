package org.stribog.tokenizer.vocabulary;

public enum SpecialTokens {

    UNK(256, "<UNK>"),
    BOS(257, "<BOS>"),
    EOS(258, "<EOS>"),
    PAD(259, "<PAD>");

    private final int id;
    private final String text;

    SpecialTokens(int id, String text) {
        this.id = id;
        this.text = text;
    }

    public int id() {
        return id;
    }

    public String text() {
        return text;
    }
}