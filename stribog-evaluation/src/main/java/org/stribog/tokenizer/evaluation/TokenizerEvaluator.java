package org.stribog.tokenizer.evaluation;

import org.stribog.tokenizer.api.Tokenizer;
import org.stribog.tokenizer.evaluation.metrics.CharacterTokenMetric;
import org.stribog.tokenizer.evaluation.metrics.CompressionMetric;
import org.stribog.tokenizer.evaluation.metrics.Metric;
import org.stribog.tokenizer.evaluation.metrics.MetricResult;
import org.stribog.tokenizer.evaluation.metrics.RoundTripMetric;
import org.stribog.tokenizer.evaluation.metrics.TokensPerWordMetric;
import org.stribog.tokenizer.evaluation.metrics.VocabularyUtilizationMetric;
import org.stribog.tokenizer.pretokenizer.PreTokenizer;
import org.stribog.tokenizer.vocabulary.Vocabulary;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Encodes the dataset once (in parallel) and runs every metric on the shared result.
 */
public class TokenizerEvaluator {

    private final Tokenizer tokenizer;
    private final Vocabulary vocabulary;
    private final PreTokenizer preTokenizer;
    private final List<Metric> metrics;

    public TokenizerEvaluator(
            Tokenizer tokenizer,
            Vocabulary vocabulary,
            PreTokenizer preTokenizer,
            List<Metric> metrics
    ) {
        this.tokenizer = tokenizer;
        this.vocabulary = vocabulary;
        this.preTokenizer = preTokenizer;
        this.metrics = List.copyOf(metrics);
    }

    public static List<Metric> defaultMetrics() {
        return List.of(
                new CompressionMetric(),
                new TokensPerWordMetric(),
                new VocabularyUtilizationMetric(),
                new RoundTripMetric(),
                new CharacterTokenMetric()
        );
    }

    public EvaluationResult evaluate(EvaluationDataset dataset, String tokenizerName) {
        long start = System.nanoTime();

        // parallelStream + collect keeps document order.
        List<EncodedDocument> encoded = dataset.documents().parallelStream()
                .map(text -> new EncodedDocument(text, tokenizer.encode(text)))
                .collect(Collectors.toList());

        long encodingMillis = (System.nanoTime() - start) / 1_000_000;

        EvaluationContext context =
                new EvaluationContext(tokenizer, vocabulary, preTokenizer, encoded);

        List<MetricResult> results = new ArrayList<>();
        for (Metric metric : metrics) {
            results.add(metric.compute(context));
        }

        return new EvaluationResult(
                tokenizerName,
                dataset.name(),
                dataset.size(),
                vocabulary.size(),
                encodingMillis,
                results
        );
    }
}
