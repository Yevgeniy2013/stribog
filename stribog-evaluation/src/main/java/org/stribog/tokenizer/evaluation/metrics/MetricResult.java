package org.stribog.tokenizer.evaluation.metrics;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Named numeric values plus free-text notes (examples, top-N lists) for one metric. */
public record MetricResult(
        String name,
        Map<String, Double> values,
        List<String> notes
) {
    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static final class Builder {
        private final String name;
        private final Map<String, Double> values = new LinkedHashMap<>();
        private final java.util.ArrayList<String> notes = new java.util.ArrayList<>();

        private Builder(String name) {
            this.name = name;
        }

        public Builder value(String key, double v) {
            values.put(key, v);
            return this;
        }

        public Builder note(String text) {
            notes.add(text);
            return this;
        }

        public MetricResult build() {
            return new MetricResult(
                    name,
                    java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)),
                    List.copyOf(notes));
        }
    }
}
