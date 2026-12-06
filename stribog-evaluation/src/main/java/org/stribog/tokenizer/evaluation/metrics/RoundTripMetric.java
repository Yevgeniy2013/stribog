package org.stribog.tokenizer.evaluation.metrics;

import org.stribog.tokenizer.evaluation.EncodedDocument;
import org.stribog.tokenizer.evaluation.EvaluationContext;

/** decode(encode(text)) must give back exactly the original text (lossless tokenizer). */
public class RoundTripMetric implements Metric {

    private static final int MAX_EXAMPLES = 5;

    @Override
    public String name() {
        return "Round trip";
    }

    @Override
    public MetricResult compute(EvaluationContext context) {
        long ok = 0;
        long failed = 0;
        MetricResult.Builder b = MetricResult.builder(name());

        for (EncodedDocument doc : context.documents()) {
            String decoded = context.tokenizer().decode(doc.tokenIds());
            if (decoded.equals(doc.text())) {
                ok++;
            } else {
                failed++;
                if (failed <= MAX_EXAMPLES) {
                    b.note("mismatch: original=" + clip(doc.text()) + " decoded=" + clip(decoded));
                }
            }
        }

        long total = ok + failed;
        return b.value("documents", total)
                .value("exact_matches", ok)
                .value("failures", failed)
                .value("exact_match_rate", total == 0 ? 1.0 : (double) ok / total)
                .build();
    }

    private static String clip(String s) {
        String t = s.length() > 80 ? s.substring(0, 80) + "…" : s;
        return "\"" + t.replace("\n", "\\n") + "\"";
    }
}
