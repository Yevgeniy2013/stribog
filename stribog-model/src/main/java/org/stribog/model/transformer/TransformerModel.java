
package org.stribog.model.transformer;

import org.nd4j.linalg.api.ndarray.INDArray;
import org.stribog.model.config.ModelConfig;
import org.stribog.model.embedding.TokenAndPositionEmbedding;
import org.stribog.model.layer.LayerNormalization;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TransformerModel {

    private final ModelConfig config;

    private final TokenAndPositionEmbedding embedding;

    private final List<TransformerBlock> blocks;

    private final LayerNormalization finalNorm;

    public TransformerModel(ModelConfig config) {

        this.config = config;

        this.embedding =
                new TokenAndPositionEmbedding(config);

        this.blocks = new ArrayList<>();

        for (int i = 0; i < config.getNumberOfLayers(); i++) {
            blocks.add(new TransformerBlock(config));
        }

        this.finalNorm =
                new LayerNormalization(
                        config.getEmbeddingDimension()
                );
    }

    public INDArray forward(int[][] tokenIds) {

        if (tokenIds == null || tokenIds.length == 0) {
            throw new IllegalArgumentException(
                    "Input token IDs cannot be empty"
            );
        }

        int sequenceLength = tokenIds[0].length;

        if (sequenceLength == 0
                || sequenceLength > config.getContextLength()) {
            throw new IllegalArgumentException(
                    "Invalid sequence length: " + sequenceLength
            );
        }

        for (int i = 0; i < tokenIds.length; i++) {

            if (tokenIds[i] == null
                    || tokenIds[i].length != sequenceLength) {
                throw new IllegalArgumentException(
                        "All sequences must have the same length"
                );
            }
        }

        // Step 1: Token and positional embeddings.
        INDArray output = embedding.forward(tokenIds);

        // Step 2: Pass through all Transformer Blocks.
        for (TransformerBlock block : blocks) {
            output = block.forward(output);
        }

        // Step 3: Final Layer Normalization.
        output = finalNorm.forward(output);

        return output;
    }

    public ModelConfig getConfig() {
        return config;
    }

    public List<TransformerBlock> getBlocks() {
        return Collections.unmodifiableList(blocks);
    }

    public TokenAndPositionEmbedding getEmbedding() {
        return embedding;
    }

    public LayerNormalization getFinalNorm() {
        return finalNorm;
    }
}
