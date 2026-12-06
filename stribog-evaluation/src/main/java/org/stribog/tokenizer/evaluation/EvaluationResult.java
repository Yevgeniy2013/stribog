package org.stribog.tokenizer.evaluation;

import org.stribog.tokenizer.evaluation.metrics.MetricResult;

import java.util.List;

public record EvaluationResult(
        String tokenizerName,
        String datasetName,
        int documents,
        int vocabularySize,
        long encodingMillis,
        List<MetricResult> metrics
) {}
