package org.stribog.tokenizer.evaluation.report;

import org.stribog.tokenizer.evaluation.EvaluationResult;
import org.stribog.tokenizer.evaluation.metrics.MetricResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/** Renders an {@link EvaluationResult} as console text, Markdown and JSON. */
public final class EvaluationReport {

    private final EvaluationResult result;

    public EvaluationReport(EvaluationResult result) {
        this.result = result;
    }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Tokenizer evaluation: ").append(result.tokenizerName()).append('\n');
        sb.append("Dataset: ").append(result.datasetName())
                .append(" (").append(result.documents()).append(" documents)\n");
        sb.append("Vocabulary size: ").append(result.vocabularySize()).append('\n');
        sb.append("Encoding time: ").append(result.encodingMillis()).append(" ms\n");

        for (MetricResult metric : result.metrics()) {
            sb.append("\n== ").append(metric.name()).append(" ==\n");
            for (Map.Entry<String, Double> e : metric.values().entrySet()) {
                sb.append(String.format("  %-42s %s%n", e.getKey(), format(e.getValue())));
            }
            for (String note : metric.notes()) {
                sb.append("  ").append(note).append('\n');
            }
        }
        return sb.toString();
    }

    public String toMarkdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Tokenizer evaluation\n\n");
        sb.append("- **Tokenizer:** ").append(result.tokenizerName()).append('\n');
        sb.append("- **Dataset:** ").append(result.datasetName())
                .append(" (").append(result.documents()).append(" documents)\n");
        sb.append("- **Vocabulary size:** ").append(result.vocabularySize()).append('\n');
        sb.append("- **Encoding time:** ").append(result.encodingMillis()).append(" ms\n");

        for (MetricResult metric : result.metrics()) {
            sb.append("\n## ").append(metric.name()).append("\n\n");
            sb.append("| Metric | Value |\n|---|---:|\n");
            for (Map.Entry<String, Double> e : metric.values().entrySet()) {
                sb.append("| ").append(e.getKey()).append(" | ")
                        .append(format(e.getValue())).append(" |\n");
            }
            if (!metric.notes().isEmpty()) {
                sb.append('\n');
                for (String note : metric.notes()) {
                    sb.append("- ").append(note.replace("|", "\\|")).append('\n');
                }
            }
        }
        return sb.toString();
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder("{\n");
        sb.append("  \"tokenizer\": ").append(quote(result.tokenizerName())).append(",\n");
        sb.append("  \"dataset\": ").append(quote(result.datasetName())).append(",\n");
        sb.append("  \"documents\": ").append(result.documents()).append(",\n");
        sb.append("  \"vocabularySize\": ").append(result.vocabularySize()).append(",\n");
        sb.append("  \"encodingMillis\": ").append(result.encodingMillis()).append(",\n");
        sb.append("  \"metrics\": {\n");

        int m = 0;
        for (MetricResult metric : result.metrics()) {
            sb.append("    ").append(quote(metric.name())).append(": {\n");
            sb.append("      \"values\": {");
            int v = 0;
            for (Map.Entry<String, Double> e : metric.values().entrySet()) {
                sb.append(v++ == 0 ? "\n" : ",\n");
                sb.append("        ").append(quote(e.getKey())).append(": ").append(number(e.getValue()));
            }
            sb.append(v == 0 ? "},\n" : "\n      },\n");
            sb.append("      \"notes\": [");
            int n = 0;
            for (String note : metric.notes()) {
                sb.append(n++ == 0 ? "\n" : ",\n");
                sb.append("        ").append(quote(note));
            }
            sb.append(n == 0 ? "]\n" : "\n      ]\n");
            sb.append("    }").append(++m < result.metrics().size() ? ",\n" : "\n");
        }
        sb.append("  }\n}\n");
        return sb.toString();
    }

    public void write(Path directory) throws IOException {
        Files.createDirectories(directory);
        Files.writeString(directory.resolve("report.md"), toMarkdown(), StandardCharsets.UTF_8);
        Files.writeString(directory.resolve("metrics.json"), toJson(), StandardCharsets.UTF_8);
    }

    private static String format(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.format(Locale.ROOT, "%,.0f", v);
        }
        return String.format(Locale.ROOT, "%.4f", v);
    }

    private static String number(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            return "null";
        }
        return v == Math.rint(v) && Math.abs(v) < 1e15
                ? String.format(Locale.ROOT, "%.0f", v)
                : String.format(Locale.ROOT, "%.6f", v);
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
}
