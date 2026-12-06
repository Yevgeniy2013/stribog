package org.stribog.tokenizer.pretokenizer;

import java.util.List;

public interface PreTokenizer {

    List<String> split(String text);

    /** Stable identifier stored with a saved tokenizer so it can be reloaded correctly. */
    default String name() {
        return getClass().getSimpleName();
    }
}