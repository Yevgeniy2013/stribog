package org.stribog.tokenizer.vocabulary;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class Vocabulary {

    private final Map<Integer, byte[]> tokens = new HashMap<>();

    public Vocabulary() {
        // Initial byte vocabulary: IDs 0-255.
        for (int i = 0; i < 256; i++) {
            tokens.put(i, new byte[]{(byte) i});
        }

        // Reserve four special-token IDs.
        for (SpecialTokens special : SpecialTokens.values()) {
            tokens.put(special.id(), new byte[0]);
        }
    }

    public void add(int id, byte[] bytes) {
        if (tokens.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Token ID already exists: " + id
            );
        }

        tokens.put(id, Arrays.copyOf(bytes, bytes.length));
    }

    public byte[] getBytes(int id) {
        byte[] bytes = tokens.get(id);

        if (bytes == null) {
            throw new IllegalArgumentException(
                    "Unknown token ID: " + id
            );
        }

        return Arrays.copyOf(bytes, bytes.length);
    }

    /** Snapshot of all tokens ordered by id (byte arrays are copies). */
    public Map<Integer, byte[]> entries() {
        Map<Integer, byte[]> copy = new TreeMap<>();
        for (Map.Entry<Integer, byte[]> e : tokens.entrySet()) {
            copy.put(e.getKey(), Arrays.copyOf(e.getValue(), e.getValue().length));
        }
        return copy;
    }

    public int size() {
        return tokens.size();
    }

    public boolean contains(int id) {
        return tokens.containsKey(id);
    }
}