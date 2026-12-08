package org.stribog.tokenizer.pretokenizer;

/** Resolves a pre-tokenizer from the name stored with a saved tokenizer. */
public final class PreTokenizers {

    private PreTokenizers() {}

    /** A null name means a tokenizer saved before names were recorded. */
    public static PreTokenizer forName(String name) {
        if (name == null || name.equals("DefaultPreTokenizer")) {
            return new DefaultPreTokenizer();
        }
        if (name.equals("SpacePrefixPreTokenizer")) {
            return new SpacePrefixPreTokenizer();
        }
        throw new IllegalArgumentException("Unknown pre-tokenizer: " + name);
    }
}
