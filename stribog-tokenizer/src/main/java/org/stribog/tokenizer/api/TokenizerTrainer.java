package org.stribog.tokenizer.api;

import java.io.IOException;
import java.nio.file.Path;

public interface TokenizerTrainer {

    Tokenizer train(Path corpusPath) throws IOException;
}