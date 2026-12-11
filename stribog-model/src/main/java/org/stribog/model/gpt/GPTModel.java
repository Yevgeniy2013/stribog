
package org.stribog.model.gpt;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.head.LanguageModelHead;
import org.stribog.model.transformer.TransformerModel;

public class GPTModel {

    private final ModelConfig config;

    private final TransformerModel transformer;

    private final LanguageModelHead languageModelHead;

    public GPTModel(ModelConfig config) {

        this.config = config;

        // Create the Transformer backbone.
        this.transformer = new TransformerModel(config);

        // Reuse the token embedding weights for weight tying.
        this.languageModelHead = new LanguageModelHead(
                config,
                transformer.getEmbedding().getTokenEmbeddingWeights()
        );
    }

    public INDArray forward(int[][] tokenIds) {

        // Step 1: Generate contextual representations.
        INDArray hiddenStates = transformer.forward(tokenIds);

        // Step 2: Convert hidden states into vocabulary logits.
        return languageModelHead.forward(hiddenStates);
    }

    public ModelConfig getConfig() {
        return config;
    }

    public TransformerModel getTransformer() {
        return transformer;
    }

    public LanguageModelHead getLanguageModelHead() {
        return languageModelHead;
    }
}
