package org.stribog.tokenizer.evaluation;

import org.stribog.tokenizer.api.Tokenizer;
import org.stribog.tokenizer.pretokenizer.PreTokenizer;
import org.stribog.tokenizer.vocabulary.Vocabulary;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Everything a metric needs: the tokenizer, its vocabulary and the pre-encoded dataset. */
public final class EvaluationContext {

    private final Tokenizer tokenizer;
    private final Vocabulary vocabulary;
    private final PreTokenizer preTokenizer;
    private final List<EncodedDocument> documents;
    private final byte[][] tokenBytes;

    public EvaluationContext(
            Tokenizer tokenizer,
            Vocabulary vocabulary,
            PreTokenizer preTokenizer,
            List<EncodedDocument> documents
    ) {
        this.tokenizer = tokenizer;
        this.vocabulary = vocabulary;
        this.preTokenizer = preTokenizer;
        this.documents = documents;

        Map<Integer, byte[]> entries = vocabulary.entries();
        int maxId = entries.keySet().stream().mapToInt(Integer::intValue).max().orElse(-1);
        this.tokenBytes = new byte[maxId + 1][];
        entries.forEach((id, bytes) -> tokenBytes[id] = bytes);
    }

    public Tokenizer tokenizer() { return tokenizer; }
    public Vocabulary vocabulary() { return vocabulary; }
    public PreTokenizer preTokenizer() { return preTokenizer; }
    public List<EncodedDocument> documents() { return documents; }

    /** Highest token id + 1 (ids may be sparse; check {@link #tokenBytes(int)} for null). */
    public int idSpace() { return tokenBytes.length; }

    /** Raw bytes of a token, or null if the id is not in the vocabulary. */
    public byte[] tokenBytes(int id) {
        return id >= 0 && id < tokenBytes.length ? tokenBytes[id] : null;
    }

    /** Human-readable token text (text if valid UTF-8, otherwise \xNN escapes). */
    public String describe(int id) {
        byte[] bytes = tokenBytes(id);
        if (bytes == null) {
            return "<missing:" + id + ">";
        }
        if (id >= 256 && id < 260) {
            return "<special:" + id + ">";
        }
        String text = new String(bytes, StandardCharsets.UTF_8);
        if (text.indexOf('\uFFFD') >= 0) {
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("\\x%02x", b & 0xFF));
            }
            return sb.toString();
        }
        return text.replace("\n", "\\n").replace("\t", "\\t").replace("\r", "\\r");
    }
}
