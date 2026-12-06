package org.stribog.tokenizer.evaluation.metrics;

import org.stribog.tokenizer.evaluation.EncodedDocument;
import org.stribog.tokenizer.evaluation.EvaluationContext;

import java.util.ArrayList;
import java.util.List;

/**
 * How much of the vocabulary is actually used. A vocabulary where many learned
 * tokens never (or almost never) occur is wasting embedding capacity.
 */
public class VocabularyUtilizationMetric implements Metric {

    private static final int FIRST_LEARNED_ID = 260;
    private static final int RARE_THRESHOLD = 5;
    private static final int TOP_N = 15;

    @Override
    public String name() {
        return "Vocabulary utilization";
    }

    @Override
    public MetricResult compute(EvaluationContext context) {
        long[] counts = new long[context.idSpace()];
        long total = 0;

        for (EncodedDocument doc : context.documents()) {
            for (int id : doc.tokenIds()) {
                if (id >= 0 && id < counts.length) {
                    counts[id]++;
                    total++;
                }
            }
        }

        int vocabSize = 0;
        int used = 0;
        int learnedTotal = 0;
        int learnedUsed = 0;
        int learnedRare = 0;
        double entropy = 0;

        for (int id = 0; id < counts.length; id++) {
            if (context.tokenBytes(id) == null) {
                continue;
            }
            vocabSize++;
            boolean learned = id >= FIRST_LEARNED_ID;
            if (learned) learnedTotal++;
            if (counts[id] > 0) {
                used++;
                if (learned) learnedUsed++;
                if (learned && counts[id] <= RARE_THRESHOLD) learnedRare++;
                double p = (double) counts[id] / total;
                entropy -= p * (Math.log(p) / Math.log(2));
            }
        }

        double maxEntropy = used > 1 ? Math.log(used) / Math.log(2) : 1.0;

        // Top tokens by frequency and cumulative coverage.
        List<Integer> ids = new ArrayList<>();
        for (int id = 0; id < counts.length; id++) {
            if (counts[id] > 0) ids.add(id);
        }
        ids.sort((a, b) -> Long.compare(counts[b], counts[a]));

        long top100 = 0;
        for (int i = 0; i < Math.min(100, ids.size()); i++) {
            top100 += counts[ids.get(i)];
        }

        MetricResult.Builder b = MetricResult.builder(name())
                .value("vocabulary_size", vocabSize)
                .value("tokens_used", used)
                .value("utilization", vocabSize == 0 ? 0 : (double) used / vocabSize)
                .value("learned_tokens", learnedTotal)
                .value("learned_tokens_used", learnedUsed)
                .value("learned_utilization", learnedTotal == 0 ? 0 : (double) learnedUsed / learnedTotal)
                .value("learned_tokens_unused", learnedTotal - learnedUsed)
                .value("learned_tokens_rare_le_" + RARE_THRESHOLD, learnedRare)
                .value("entropy_bits", entropy)
                .value("normalized_entropy", entropy / maxEntropy)
                .value("top100_token_coverage", total == 0 ? 0 : (double) top100 / total);

        for (int i = 0; i < Math.min(TOP_N, ids.size()); i++) {
            int id = ids.get(i);
            b.note(String.format("top %2d: id=%d [%s] %.3f%%", i + 1, id,
                    context.describe(id), 100.0 * counts[id] / total));
        }
        return b.build();
    }
}
