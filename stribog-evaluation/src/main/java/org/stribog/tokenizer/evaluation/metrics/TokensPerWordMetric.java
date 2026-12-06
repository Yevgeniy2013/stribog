package org.stribog.tokenizer.evaluation.metrics;

import org.stribog.tokenizer.evaluation.EncodedDocument;
import org.stribog.tokenizer.evaluation.EvaluationContext;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tokens needed per word ("fertility"), measured inside the real encoded text: the
 * number of tokens that overlap each word's bytes. Words are letter sequences, optionally with
 * internal apostrophes/hyphens (п'ять, юридично-правовий). Reported overall and for
 * Cyrillic vs Latin words. Lower is better; 1.0 means every word is a single token.
 */
public class TokensPerWordMetric implements Metric {

    private static final Pattern WORD = Pattern.compile(
            "[\\p{L}\\p{M}]+(?:['’ʼ-][\\p{L}\\p{M}]+)*");

    @Override
    public String name() {
        return "Tokens per word";
    }

    @Override
    public MetricResult compute(EvaluationContext context) {
        Stats all = new Stats();
        Stats cyrillic = new Stats();
        Stats latin = new Stats();
        java.util.Set<String> distinct = new java.util.HashSet<>();

        for (EncodedDocument doc : context.documents()) {
            String text = doc.text();
            int[] ids = doc.tokenIds();

            // Byte range [tokenStart[i], tokenEnd[i]) of each token within the UTF-8 text.
            long[] tokenEnd = new long[ids.length];
            long position = 0;
            for (int i = 0; i < ids.length; i++) {
                byte[] bytes = context.tokenBytes(ids[i]);
                position += bytes == null ? 0 : bytes.length;
                tokenEnd[i] = position;
            }

            // Map char index -> byte offset.
            int[] byteOffset = new int[text.length() + 1];
            int bytePos = 0;
            for (int c = 0; c < text.length(); ) {
                int cp = text.codePointAt(c);
                int chars = Character.charCount(cp);
                int len = utf8Length(cp);
                for (int k = 0; k < chars; k++) {
                    byteOffset[c + k] = bytePos;
                }
                bytePos += len;
                c += chars;
            }
            byteOffset[text.length()] = bytePos;

            // Words are in increasing order, so one forward pass over the tokens suffices.
            Matcher m = WORD.matcher(text);
            int token = 0;
            while (m.find()) {
                long wordStart = byteOffset[m.start()];
                long wordEnd = byteOffset[m.end()];

                while (token < ids.length && tokenEnd[token] <= wordStart) {
                    token++;
                }
                // Count tokens that overlap the word. A token carrying the word's
                // leading space (" на") still counts as one token for that word.
                int count = 0;
                int t = token;
                long tokenStart = t == 0 ? 0 : tokenEnd[t - 1];
                while (t < ids.length && tokenStart < wordEnd) {
                    count++;
                    tokenStart = tokenEnd[t];
                    t++;
                }

                String word = m.group();
                distinct.add(word);
                all.add(count, 1);
                switch (script(word)) {
                    case CYRILLIC -> cyrillic.add(count, 1);
                    case LATIN -> latin.add(count, 1);
                    default -> { }
                }
            }
        }

        MetricResult.Builder b = MetricResult.builder(name());
        all.write(b, "");
        cyrillic.write(b, "cyrillic_");
        latin.write(b, "latin_");
        b.value("distinct_words", distinct.size());
        return b.build();
    }

    private static int utf8Length(int cp) {
        if (cp < 0x80) return 1;
        if (cp < 0x800) return 2;
        if (cp < 0x10000) return 3;
        return 4;
    }

    private static Character.UnicodeScript script(String word) {
        return Character.UnicodeScript.of(word.codePointAt(0));
    }

    /** Frequency-weighted statistics over token counts. */
    private static final class Stats {
        private final Map<Integer, Long> histogram = new HashMap<>();
        private long words;
        private long tokens;

        void add(int tokenCount, long occurrences) {
            histogram.merge(tokenCount, occurrences, Long::sum);
            words += occurrences;
            tokens += (long) tokenCount * occurrences;
        }

        void write(MetricResult.Builder b, String prefix) {
            b.value(prefix + "words", words);
            if (words == 0) {
                return;
            }
            Integer[] keys = histogram.keySet().toArray(new Integer[0]);
            Arrays.sort(keys);

            long single = histogram.getOrDefault(1, 0L);
            long fourPlus = 0;
            for (int k : keys) {
                if (k >= 4) fourPlus += histogram.get(k);
            }

            b.value(prefix + "tokens_per_word_mean", (double) tokens / words);
            b.value(prefix + "tokens_per_word_p50", weightedPercentile(keys, 0.50));
            b.value(prefix + "tokens_per_word_p95", weightedPercentile(keys, 0.95));
            b.value(prefix + "tokens_per_word_max", keys[keys.length - 1]);
            b.value(prefix + "single_token_word_share", (double) single / words);
            b.value(prefix + "four_plus_token_word_share", (double) fourPlus / words);
        }

        private double weightedPercentile(Integer[] sortedKeys, double p) {
            long target = (long) Math.ceil(p * words);
            long cumulative = 0;
            for (int k : sortedKeys) {
                cumulative += histogram.get(k);
                if (cumulative >= target) {
                    return k;
                }
            }
            return sortedKeys[sortedKeys.length - 1];
        }
    }
}
