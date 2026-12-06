package org.stribog.tokenizer.evaluation;

import org.stribog.tokenizer.bpe.BpeTokenizer;
import org.stribog.tokenizer.evaluation.report.EvaluationReport;
import org.stribog.tokenizer.serialization.TokenizerSerializer;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Usage: TokenizerEvaluationApplication [tokenizerDir] [datasetFile] [maxDocuments]
 * Defaults: data/tokenizer-space-prefix, data/processed/social-cleaned.txt, 100000.
 * Relative paths are resolved against the project root (the nearest parent
 * directory containing a "data" folder). Reports go to data/evaluation/<tokenizerDirName>/.
 */
public class TokenizerEvaluationApplication {

    public static void main(String[] args) throws Exception {

        Path root = findProjectRoot();

        Path tokenizerDir = root.resolve(args.length > 0 ? args[0] : "data/tokenizer-space-prefix");
        Path datasetFile = root.resolve(args.length > 1 ? args[1] : "data/processed/social-cleaned.txt");
        int maxDocuments = args.length > 2 ? Integer.parseInt(args[2]) : 100_000;
        Path reportDir = root.resolve("data/evaluation").resolve(tokenizerDir.getFileName());

        System.out.println("Loading tokenizer from " + tokenizerDir);
        BpeTokenizer tokenizer = TokenizerSerializer.load(tokenizerDir);

        System.out.println("Sampling up to " + maxDocuments + " documents from " + datasetFile);
        EvaluationDataset dataset =
                EvaluationDataset.sampleFromFile(datasetFile, maxDocuments, 42L);

        TokenizerEvaluator evaluator = new TokenizerEvaluator(
                tokenizer,
                tokenizer.getVocabulary(),
                tokenizer.getPreTokenizer(),
                TokenizerEvaluator.defaultMetrics()
        );

        EvaluationResult result = evaluator.evaluate(dataset, tokenizerDir.getFileName().toString());

        EvaluationReport report = new EvaluationReport(result);
        System.out.println();
        System.out.println(report.toText());

        report.write(reportDir);
        System.out.println("Report written to " + reportDir);
    }

    private static Path findProjectRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.isDirectory(dir.resolve("data"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException(
                "Could not find a 'data' directory in or above " + Path.of("").toAbsolutePath());
    }
}
