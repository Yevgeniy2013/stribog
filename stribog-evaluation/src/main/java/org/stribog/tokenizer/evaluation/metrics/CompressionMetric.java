package org.stribog.tokenizer.evaluation.metrics;

import org.stribog.tokenizer.evaluation.EncodedDocument;
import org.stribog.tokenizer.evaluation.EvaluationContext;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** How much shorter the token sequence is than the raw text. Higher chars/token = better. */
public class CompressionMetric implements Metric {

    @Override
    public String name() {
        return "Compression";
    }

    @Override
    public MetricResult compute(EvaluationContext context) {
        long chars = 0;
        long bytes = 0;
        long tokens = 0;
        int[] perDoc = new int[context.documents().size()];

        int i = 0;
        for (EncodedDocument doc : context.documents()) {
            chars += doc.text().codePointCount(0, doc.text().length());
            bytes += doc.text().getBytes(StandardCharsets.UTF_8).length;
            tokens += doc.tokenIds().length;
            perDoc[i++] = doc.tokenIds().length;
        }
        Arrays.sort(perDoc);

        return MetricResult.builder(name())
                .value("documents", perDoc.length)
                .value("characters", chars)
                .value("bytes", bytes)
                .value("tokens", tokens)
                .value("chars_per_token", ratio(chars, tokens))
                .value("bytes_per_token", ratio(bytes, tokens))
                .value("tokens_per_1000_chars", 1000.0 * ratio(tokens, chars))
                .value("tokens_per_document_mean", ratio(tokens, perDoc.length))
                .value("tokens_per_document_p50", percentile(perDoc, 0.50))
                .value("tokens_per_document_p95", percentile(perDoc, 0.95))
                .value("tokens_per_document_max", perDoc.length == 0 ? 0 : perDoc[perDoc.length - 1])
                .build();
    }

    static double ratio(double a, double b) {
        return b == 0 ? 0.0 : a / b;
    }

    static double percentile(int[] sorted, double p) {
        if (sorted.length == 0) {
            return 0;
        }
        int index = (int) Math.min(sorted.length - 1, Math.ceil(p * sorted.length) - 1);
        return sorted[Math.max(index, 0)];
    }
}
