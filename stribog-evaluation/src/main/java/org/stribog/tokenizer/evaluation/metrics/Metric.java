package org.stribog.tokenizer.evaluation.metrics;

import org.stribog.tokenizer.evaluation.EvaluationContext;

public interface Metric {

    String name();

    MetricResult compute(EvaluationContext context);
}
