package org.stribog.tokenizer;

import org.stribog.tokenizer.api.Tokenizer;
import org.stribog.tokenizer.bpe.BpeTokenizer;
import org.stribog.tokenizer.bpe.BpeTrainer;
import org.stribog.tokenizer.serialization.TokenizerSerializer;
import org.stribog.tokenizer.model.TokenizerConfig;
import org.stribog.tokenizer.pretokenizer.PreTokenizer;
import org.stribog.tokenizer.pretokenizer.SpacePrefixPreTokenizer;

import java.nio.file.Path;
import java.util.Arrays;

public class TokenizerApplication {

    public static void main(String[] args) throws Exception {

        Path corpus = Path.of(
                "data/processed/social-cleaned.txt"
        );

        // Optional arguments: [vocabularySize] [outputDirectory]
        TokenizerConfig config = args.length > 0
                ? new TokenizerConfig(Integer.parseInt(args[0]), true)
                : TokenizerConfig.defaults();

        // Space attached to the following word (" на"), GPT-2 style: no separate space tokens.
        PreTokenizer preTokenizer = new SpacePrefixPreTokenizer();

        BpeTrainer trainer = new BpeTrainer(
                config,
                preTokenizer
        );

        System.out.println("Training Stribog tokenizer...");

        Tokenizer tokenizer = trainer.train(corpus);

        // Persist the trained tokenizer (vocab.tsv + merges.txt) and verify the round trip.
        Path outputDir = Path.of(args.length > 1 ? args[1] : "data/tokenizer-space-prefix");
        TokenizerSerializer.save((BpeTokenizer) tokenizer, outputDir);
        System.out.println("Saved tokenizer to: " + outputDir.toAbsolutePath());

        Tokenizer loaded = TokenizerSerializer.load(outputDir);

        System.out.println(
                "Vocabulary size: " + tokenizer.getVocabularySize()
        );

        String text = "Привіт! Це перший тест токенізатора Stribog.";

        int[] tokens = tokenizer.encode(text);

        System.out.println("Original: " + text);
        System.out.println("Token IDs: " + Arrays.toString(tokens));
        System.out.println("Token count: " + tokens.length);

        String decoded = tokenizer.decode(tokens);

        System.out.println("Decoded: " + decoded);
        System.out.println("Equal: " + text.equals(decoded));
        System.out.println("Reloaded tokenizer matches: "
                + Arrays.equals(tokens, loaded.encode(text)));
    }
}