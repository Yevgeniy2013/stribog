package org.stribog.tokenizer.serialization;

import org.stribog.tokenizer.bpe.BpeTokenizer;
import org.stribog.tokenizer.model.MergeRule;
import org.stribog.tokenizer.pretokenizer.PreTokenizer;
import org.stribog.tokenizer.pretokenizer.PreTokenizers;
import org.stribog.tokenizer.vocabulary.Vocabulary;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Plain-text, lossless tokenizer persistence. Writes two files into a directory:
 *
 * <pre>
 * vocab.tsv   id TAB hex-bytes TAB readable-form      (one line per token, by id)
 * merges.txt  leftId TAB rightId TAB mergedId TAB readable-left TAB readable-right
 *             (one line per merge rule, in rank order: line 1 = rank 0)
 * </pre>
 *
 * tokenizer.properties   preTokenizer=<name>, vocabularySize, merges
 *
 * Only the first columns of the tsv/txt files are read back; readable columns are
 * for humans. The pre-tokenizer is code, so only its name is stored; load(dir)
 * resolves it via {@link PreTokenizers}.
 */
public final class TokenizerSerializer {

    public static final String VOCAB_FILE = "vocab.tsv";
    public static final String MERGES_FILE = "merges.txt";
    public static final String PROPERTIES_FILE = "tokenizer.properties";
    private static final int FIRST_LEARNED_ID = 260;

    private TokenizerSerializer() {}

    public static void save(BpeTokenizer tokenizer, Path directory) throws IOException {
        Files.createDirectories(directory);
        Vocabulary vocabulary = tokenizer.getVocabulary();

        try (BufferedWriter out = Files.newBufferedWriter(
                directory.resolve(VOCAB_FILE), StandardCharsets.UTF_8)) {
            for (Map.Entry<Integer, byte[]> e : vocabulary.entries().entrySet()) {
                out.write(e.getKey() + "\t"
                        + HexFormat.of().formatHex(e.getValue()) + "\t"
                        + readable(e.getKey(), e.getValue()));
                out.newLine();
            }
        }

        Properties props = new Properties();
        props.setProperty("preTokenizer", tokenizer.getPreTokenizer().name());
        props.setProperty("vocabularySize", String.valueOf(vocabulary.size()));
        props.setProperty("merges", String.valueOf(tokenizer.getMerges().size()));
        try (BufferedWriter out = Files.newBufferedWriter(
                directory.resolve(PROPERTIES_FILE), StandardCharsets.UTF_8)) {
            props.store(out, "Stribog tokenizer");
        }

        try (BufferedWriter out = Files.newBufferedWriter(
                directory.resolve(MERGES_FILE), StandardCharsets.UTF_8)) {
            for (MergeRule rule : tokenizer.getMerges()) {
                out.write(rule.leftTokenId() + "\t"
                        + rule.rightTokenId() + "\t"
                        + rule.mergedTokenId() + "\t"
                        + readable(rule.leftTokenId(), vocabulary.getBytes(rule.leftTokenId())) + "\t"
                        + readable(rule.rightTokenId(), vocabulary.getBytes(rule.rightTokenId())));
                out.newLine();
            }
        }
    }

    /** Loads a tokenizer using the pre-tokenizer recorded when it was saved. */
    public static BpeTokenizer load(Path directory) throws IOException {
        Path props = directory.resolve(PROPERTIES_FILE);
        String name = null;
        if (Files.exists(props)) {
            Properties p = new Properties();
            try (BufferedReader in = Files.newBufferedReader(props, StandardCharsets.UTF_8)) {
                p.load(in);
            }
            name = p.getProperty("preTokenizer");
        }
        // Directories saved before tokenizer.properties existed used the default one.
        return load(directory, PreTokenizers.forName(name));
    }

    public static BpeTokenizer load(Path directory, PreTokenizer preTokenizer) throws IOException {
        Vocabulary vocabulary = new Vocabulary(); // ids 0..259 are built in

        try (BufferedReader in = Files.newBufferedReader(
                directory.resolve(VOCAB_FILE), StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] cols = line.split("\t", -1);
                int id = Integer.parseInt(cols[0]);
                if (id >= FIRST_LEARNED_ID) {
                    vocabulary.add(id, HexFormat.of().parseHex(cols[1]));
                }
            }
        }

        List<MergeRule> merges = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(
                directory.resolve(MERGES_FILE), StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] cols = line.split("\t", -1);
                merges.add(new MergeRule(
                        Integer.parseInt(cols[0]),
                        Integer.parseInt(cols[1]),
                        Integer.parseInt(cols[2]),
                        merges.size()));
            }
        }

        return new BpeTokenizer(vocabulary, merges, preTokenizer);
    }

    /** Human-readable form: text if valid UTF-8, otherwise \xNN escapes. */
    private static String readable(int id, byte[] bytes) {
        if (id >= 256 && id < FIRST_LEARNED_ID) {
            return "<special:" + id + ">";
        }
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("\\x%02x", b & 0xFF));
            }
            return sb.toString();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\t') sb.append("\\t");
            else if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else if (c < 0x20 || c == 0x7F) sb.append(String.format("\\x%02x", (int) c));
            else sb.append(c);
        }
        return sb.toString();
    }
}
