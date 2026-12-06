package org.stribog.tokenizer.bpe;

import org.stribog.tokenizer.api.Tokenizer;
import org.stribog.tokenizer.model.MergeRule;
import org.stribog.tokenizer.pretokenizer.PreTokenizer;
import org.stribog.tokenizer.vocabulary.Vocabulary;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BpeTokenizer implements Tokenizer {

    private final Vocabulary vocabulary;
    private final List<MergeRule> merges;
    private final PreTokenizer preTokenizer;

    /** (left,right) pair -> {rank, mergedTokenId}; lower rank merges first. */
    private final Map<Long, int[]> mergeTable = new HashMap<>();

    public BpeTokenizer(
            Vocabulary vocabulary,
            List<MergeRule> merges,
            PreTokenizer preTokenizer
    ) {
        this.vocabulary = vocabulary;
        this.merges = List.copyOf(merges);
        this.preTokenizer = preTokenizer;

        for (MergeRule rule : this.merges) {
            mergeTable.put(
                    key(rule.leftTokenId(), rule.rightTokenId()),
                    new int[] {rule.rank(), rule.mergedTokenId()});
        }
    }

    @Override
    public int[] encode(String text) {

        List<Integer> result = new ArrayList<>();

        for (String segment : preTokenizer.split(text)) {
            for (int id : encodeSegment(segment)) {
                result.add(id);
            }
        }

        return result.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Applies merges by repeatedly merging the adjacent pair with the lowest
     * rank. Equivalent to applying every rule in rank order, but costs
     * O(segment length) per merge instead of O(number of rules).
     */
    private int[] encodeSegment(String segment) {
        byte[] bytes = segment.getBytes(StandardCharsets.UTF_8);
        int[] ids = new int[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            ids[i] = Byte.toUnsignedInt(bytes[i]);
        }
        int length = ids.length;

        while (length > 1) {
            int bestRank = Integer.MAX_VALUE;
            int bestMerged = -1;
            int bestLeft = -1;
            int bestRight = -1;

            for (int i = 0; i < length - 1; i++) {
                int[] entry = mergeTable.get(key(ids[i], ids[i + 1]));
                if (entry != null && entry[0] < bestRank) {
                    bestRank = entry[0];
                    bestMerged = entry[1];
                    bestLeft = ids[i];
                    bestRight = ids[i + 1];
                }
            }

            if (bestMerged < 0) {
                break;
            }

            int out = 0;
            int i = 0;
            while (i < length) {
                if (i < length - 1 && ids[i] == bestLeft && ids[i + 1] == bestRight) {
                    ids[out++] = bestMerged;
                    i += 2;
                } else {
                    ids[out++] = ids[i++];
                }
            }
            length = out;
        }

        return length == ids.length ? ids : Arrays.copyOf(ids, length);
    }

    private static long key(int left, int right) {
        return ((long) left << 32) | (right & 0xFFFFFFFFL);
    }

    @Override
    public String decode(int[] tokenIds) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        for (int tokenId : tokenIds) {

            if (tokenId >= 256 && tokenId <= 259) {
                continue;
            }

            byte[] bytes = vocabulary.getBytes(tokenId);
            output.writeBytes(bytes);
        }

        return output.toString(StandardCharsets.UTF_8);
    }

    public Vocabulary getVocabulary() {
        return vocabulary;
    }

    public PreTokenizer getPreTokenizer() {
        return preTokenizer;
    }

    public List<MergeRule> getMerges() {
        return merges;
    }

    @Override
    public int getVocabularySize() {
        return vocabulary.size();
    }
}