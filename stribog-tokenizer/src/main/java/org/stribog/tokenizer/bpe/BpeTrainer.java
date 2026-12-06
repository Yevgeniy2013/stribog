package org.stribog.tokenizer.bpe;

import org.stribog.tokenizer.api.Tokenizer;
import org.stribog.tokenizer.api.TokenizerTrainer;
import org.stribog.tokenizer.model.MergeRule;
import org.stribog.tokenizer.model.TokenizerConfig;
import org.stribog.tokenizer.pretokenizer.PreTokenizer;
import org.stribog.tokenizer.vocabulary.Vocabulary;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Byte-level BPE trainer.
 *
 * Memory/time: the corpus is reduced to unique pre-tokenized segments with
 * frequencies, pair counts are maintained incrementally, and a pair -> words
 * index means each merge only touches the words that actually contain the pair.
 * Merge order and tie-breaking (highest count, then lowest left id, then lowest
 * right id) are identical to the original naive implementation.
 */
public class BpeTrainer implements TokenizerTrainer {

    private static final int LOG_EVERY = 500;

    private record HeapEntry(long count, int left, int right) {}

    /** Minimal growable int list (avoids boxing for the pair index). */
    private static final class IntList {
        int[] data = new int[4];
        int size;

        void add(int v) {
            if (size > 0 && data[size - 1] == v) {
                return; // cheap consecutive-duplicate guard
            }
            if (size == data.length) {
                data = Arrays.copyOf(data, size * 2);
            }
            data[size++] = v;
        }
    }

    private final TokenizerConfig config;
    private final PreTokenizer preTokenizer;

    // Training state
    private int[][] words;
    private int[] lengths;
    private long[] frequencies;
    private final Map<Long, long[]> pairCounts = new HashMap<>();
    private final Map<Long, IntList> pairWords = new HashMap<>();

    public BpeTrainer(
            TokenizerConfig config,
            PreTokenizer preTokenizer
    ) {
        this.config = config;
        this.preTokenizer = preTokenizer;
    }

    @Override
    public Tokenizer train(Path corpusPath) throws IOException {

        Vocabulary vocabulary = new Vocabulary();
        List<MergeRule> merges = new ArrayList<>();

        loadUniqueWords(corpusPath);

        // Initial pair statistics and heap.
        for (int w = 0; w < words.length; w++) {
            addPairs(w, 1, -2, null);
        }

        PriorityQueue<HeapEntry> heap = new PriorityQueue<>((a, b) -> {
            int c = Long.compare(b.count(), a.count());
            if (c != 0) return c;
            c = Integer.compare(a.left(), b.left());
            if (c != 0) return c;
            return Integer.compare(a.right(), b.right());
        });
        for (Map.Entry<Long, long[]> e : pairCounts.entrySet()) {
            if (e.getValue()[0] > 0) {
                heap.add(entry(e.getKey(), e.getValue()[0]));
            }
        }

        int nextTokenId = 260;

        while (vocabulary.size() < config.vocabularySize()) {

            HeapEntry best = pollBest(heap);
            if (best == null) {
                break;
            }

            byte[] leftBytes = vocabulary.getBytes(best.left());
            byte[] rightBytes = vocabulary.getBytes(best.right());
            byte[] mergedBytes = new byte[leftBytes.length + rightBytes.length];
            System.arraycopy(leftBytes, 0, mergedBytes, 0, leftBytes.length);
            System.arraycopy(rightBytes, 0, mergedBytes, leftBytes.length, rightBytes.length);

            int mergedTokenId = nextTokenId++;

            vocabulary.add(mergedTokenId, mergedBytes);
            merges.add(new MergeRule(
                    best.left(), best.right(), mergedTokenId, merges.size()));

            applyMerge(best, mergedTokenId, heap);

            if (merges.size() % LOG_EVERY == 0) {
                System.out.println("Merges: " + merges.size()
                        + " / " + (config.vocabularySize() - 260));
            }
        }

        return new BpeTokenizer(vocabulary, merges, preTokenizer);
    }

    /** Streams the corpus and keeps one entry per distinct segment. */
    private void loadUniqueWords(Path corpusPath) throws IOException {
        Map<String, long[]> counts = new HashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(
                corpusPath, StandardCharsets.UTF_8)) {

            String line;
            while ((line = reader.readLine()) != null) {
                for (String segment : preTokenizer.split(line)) {
                    if (!segment.isEmpty()) {
                        counts.computeIfAbsent(segment, k -> new long[1])[0]++;
                    }
                }
            }
        }

        int n = counts.size();
        words = new int[n][];
        lengths = new int[n];
        frequencies = new long[n];

        int i = 0;
        for (Map.Entry<String, long[]> e : counts.entrySet()) {
            byte[] bytes = e.getKey().getBytes(StandardCharsets.UTF_8);
            int[] ids = new int[bytes.length];
            for (int k = 0; k < bytes.length; k++) {
                ids[k] = Byte.toUnsignedInt(bytes[k]);
            }
            words[i] = ids;
            lengths[i] = ids.length;
            frequencies[i] = e.getValue()[0];
            i++;
        }
        counts.clear();

        System.out.println("Unique segments: " + n);
    }

    /** Pops heap entries until one matches the current pair count. */
    private HeapEntry pollBest(PriorityQueue<HeapEntry> heap) {
        HeapEntry e;
        while ((e = heap.poll()) != null) {
            long[] current = pairCounts.get(key(e.left(), e.right()));
            if (current != null && current[0] == e.count() && e.count() > 0) {
                return e;
            }
        }
        return null;
    }

    private void applyMerge(
            HeapEntry best,
            int mergedId,
            PriorityQueue<HeapEntry> heap
    ) {
        long pairKey = key(best.left(), best.right());
        IntList affected = pairWords.remove(pairKey);
        if (affected == null) {
            return;
        }

        Set<Long> touched = new HashSet<>();

        for (int k = 0; k < affected.size; k++) {
            int w = affected.data[k];
            int[] word = words[w];
            int len = lengths[w];

            if (!containsPair(word, len, best.left(), best.right())) {
                continue; // stale index entry
            }

            addPairs(w, -1, -1, touched);

            int out = 0;
            int i = 0;
            while (i < len) {
                if (i < len - 1
                        && word[i] == best.left()
                        && word[i + 1] == best.right()) {
                    word[out++] = mergedId;
                    i += 2;
                } else {
                    word[out++] = word[i++];
                }
            }
            lengths[w] = out;

            addPairs(w, 1, mergedId, touched);
        }

        for (long t : touched) {
            long[] c = pairCounts.get(t);
            if (c != null && c[0] > 0) {
                heap.add(entry(t, c[0]));
            }
        }
    }

    /**
     * Adds (sign=+1) or removes (sign=-1) the word's adjacent pairs from the
     * counts. indexId: -2 = index every pair, -1 = index none, otherwise index
     * only pairs that involve that token id.
     */
    private void addPairs(int w, int sign, int indexId, Set<Long> touched) {
        int[] word = words[w];
        int len = lengths[w];
        long weight = sign * frequencies[w];

        for (int i = 0; i < len - 1; i++) {
            int l = word[i];
            int r = word[i + 1];
            long k = key(l, r);

            pairCounts.computeIfAbsent(k, x -> new long[1])[0] += weight;

            if (touched != null) {
                touched.add(k);
            }
            if (indexId == -2 || (indexId >= 0 && (l == indexId || r == indexId))) {
                pairWords.computeIfAbsent(k, x -> new IntList()).add(w);
            }
        }
    }

    private static boolean containsPair(int[] word, int len, int left, int right) {
        for (int i = 0; i < len - 1; i++) {
            if (word[i] == left && word[i + 1] == right) {
                return true;
            }
        }
        return false;
    }

    private static long key(int left, int right) {
        return ((long) left << 32) | (right & 0xFFFFFFFFL);
    }

    private static HeapEntry entry(long key, long count) {
        return new HeapEntry(count, (int) (key >>> 32), (int) key);
    }
}
