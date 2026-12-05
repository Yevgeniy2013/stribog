
package org.stribog.data;

import org.stribog.data.cleaner.AdvancedCleaningConfig;
import org.stribog.data.cleaner.AdvancedTextCleaner;
import org.stribog.data.model.CleaningStatistics;
import org.stribog.data.model.DatasetSource;
import org.stribog.data.pipeline.CorpusCleaningPipeline;
import org.stribog.data.reader.CorpusReader;

import java.nio.file.Files;
import java.nio.file.Path;

public class DataCleaningApplication {

    public static void main(String[] args) throws Exception {

        Path projectRoot = findProjectRoot();

        Path input = projectRoot.resolve(
                "data/raw/ubertext.social.filter_rus_gcld+short.text_only.txt.bz2"
        );

        Path output = projectRoot.resolve(
                "data/processed/social-cleaned.txt"
        );

        // Configure cleaning
        // The corpus is one document per line, so flatten to a single line
        // (preserveParagraphs=false) to keep that output format intact.
        AdvancedCleaningConfig config = AdvancedCleaningConfig.builder()
                .preserveParagraphs(false)
                .minimumCharacters(10)
                .build();

        // Create components
        CorpusReader reader = new CorpusReader();

        AdvancedTextCleaner cleaner =
                new AdvancedTextCleaner(config);

        CorpusCleaningPipeline pipeline =
                new CorpusCleaningPipeline(reader, cleaner);

        // Execute pipeline
        CleaningStatistics statistics = pipeline.process(
                input,
                output,
                DatasetSource.FICTION
        );

        // Print results
        System.out.println("Cleaning completed!");
        System.out.println("Documents read: "
                + statistics.documentsRead());

        System.out.println("Documents cleaned: "
                + statistics.documentsCleaned());

        System.out.println("Documents rejected: "
                + statistics.documentsRejected());

        System.out.println("Duplicates: "
                + statistics.duplicateDocuments());

        System.out.println("Original characters: "
                + statistics.originalCharacters());

        System.out.println("Cleaned characters: "
                + statistics.cleanedCharacters());

        System.out.println("Output: " + output.toAbsolutePath());
    }

    /**
     * Walks up from the current working directory until a directory containing
     * "data/raw" is found, so the app works whether it is launched from the
     * project root or from a module directory.
     */
    private static Path findProjectRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.isDirectory(dir.resolve("data").resolve("raw"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException(
                "Could not find a 'data/raw' directory in or above "
                        + Path.of("").toAbsolutePath());
    }
}
