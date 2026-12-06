package org.stribog.tokenizer.evaluation.metrics;

import org.stribog.tokenizer.evaluation.EncodedDocument;
import org.stribog.tokenizer.evaluation.EvaluationContext;

import java.nio.charset.StandardCharsets;

/**
 * Character-level behaviour. Byte tokens (ids 0-255) are the fallback for text the
 * vocabulary cannot merge; a high share of them, especially bytes >= 0x80 that split
 * a Cyrillic letter in two, signals poor coverage. Also checks that every Ukrainian
 * letter exists as a single token.
 */
public class CharacterTokenMetric implements Metric {

    private static final String UKRAINIAN_ALPHABET =
            "абвгґдеєжзиіїйклмнопрстуфхцчшщьюя";

    @Override
    public String name() {
        return "Character tokens";
    }

    @Override
    public MetricResult compute(EvaluationContext context) {
        long tokens = 0;
        long byteTokens = 0;
        long highByteTokens = 0;
        long singleCharTokens = 0;
        long nonAsciiChars = 0;

        for (EncodedDocument doc : context.documents()) {
            nonAsciiChars += doc.text().codePoints().filter(cp -> cp > 127).count();
            for (int id : doc.tokenIds()) {
                tokens++;
                if (id < 256) {
                    byteTokens++;
                    if (id >= 128) highByteTokens++;
                }
                byte[] bytes = context.tokenBytes(id);
                if (bytes != null && id >= 260) {
                    String s = new String(bytes, StandardCharsets.UTF_8);
                    if (s.indexOf('\uFFFD') < 0 && s.codePointCount(0, s.length()) == 1) {
                        singleCharTokens++;
                    }
                }
            }
        }

        MetricResult.Builder b = MetricResult.builder(name())
                .value("byte_token_share", share(byteTokens, tokens))
                .value("high_byte_token_share", share(highByteTokens, tokens))
                .value("single_character_token_share", share(singleCharTokens, tokens))
                .value("high_byte_tokens_per_non_ascii_char", share(highByteTokens, nonAsciiChars));

        // Alphabet coverage: every lower- and upper-case Ukrainian letter as one token.
        int letters = 0;
        int covered = 0;
        StringBuilder missing = new StringBuilder();
        for (String lower : UKRAINIAN_ALPHABET.split("")) {
            for (String letter : new String[] {lower, lower.toUpperCase()}) {
                letters++;
                if (hasToken(context, letter.getBytes(StandardCharsets.UTF_8))) {
                    covered++;
                } else {
                    missing.append(letter);
                }
            }
        }
        b.value("ukrainian_alphabet_single_token_coverage", share(covered, letters));
        if (missing.length() > 0) {
            b.note("letters without a single token: " + missing);
        }
        return b.build();
    }

    private static boolean hasToken(EvaluationContext context, byte[] target) {
        for (int id = 260; id < context.idSpace(); id++) {
            byte[] bytes = context.tokenBytes(id);
            if (bytes != null && java.util.Arrays.equals(bytes, target)) {
                return true;
            }
        }
        return false;
    }

    private static double share(double part, double whole) {
        return whole == 0 ? 0.0 : part / whole;
    }
}
