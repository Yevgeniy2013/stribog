
package org.stribog.dataset;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

/**
 * Reads binary datasets containing int32 little-endian token IDs.
 *
 * File format:
 *   [tokenId][tokenId][tokenId]...
 *
 * Each token ID occupies 4 bytes.
 */
public class TokenDatasetReader implements AutoCloseable {

    private static final int BYTES_PER_TOKEN = Integer.BYTES;

    private final Path file;
    private final int vocabularySize;
    private final long tokenCount;

    private final FileChannel channel;
    private final ByteBuffer buffer;

    private long position;

    public TokenDatasetReader(Path file, int vocabularySize)
            throws IOException {

        if (vocabularySize <= 0) {
            throw new IllegalArgumentException(
                    "Vocabulary size must be positive");
        }

        this.file = file;
        this.vocabularySize = vocabularySize;

        long fileSize = Files.size(file);

        if (fileSize % BYTES_PER_TOKEN != 0) {
            throw new IOException(
                    "Invalid binary dataset size: " + fileSize
                            + " bytes. Expected a multiple of 4.");
        }

        this.tokenCount = fileSize / BYTES_PER_TOKEN;

        this.channel = FileChannel.open(
                file, StandardOpenOption.READ);

        this.buffer = ByteBuffer.allocateDirect(8192)
                .order(ByteOrder.LITTLE_ENDIAN);

        this.buffer.limit(0);
    }

    public boolean hasNext() throws IOException {
        return position < tokenCount;
    }

    /**
     * Reads the next token ID.
     */

    public int readToken() throws IOException {

        if (!hasNext()) {
            throw new EOFException("End of dataset reached");
        }

        if (buffer.remaining() < BYTES_PER_TOKEN) {

            buffer.compact();

            while (buffer.position() < BYTES_PER_TOKEN) {
                int read = channel.read(buffer);

                if (read < 0) {
                    throw new EOFException("Unexpected end of file");
                }
            }

            buffer.flip();
        }

        int tokenId = buffer.getInt();

        if (tokenId < 0 || tokenId >= vocabularySize) {
            throw new IOException(
                    "Invalid token ID " + tokenId
                            + " at position " + position);
        }

        position++;

        return tokenId;
    }


    /**
     * Reads up to the requested number of tokens.
     */
    public int[] readTokens(int count) throws IOException {

        if (count < 0) {
            throw new IllegalArgumentException(
                    "Count cannot be negative");
        }

        int actualCount = (int) Math.min(count, tokenCount - position);

        int[] tokens = new int[actualCount];

        for (int i = 0; i < actualCount; i++) {
            tokens[i] = readToken();
        }

        return tokens;
    }

    public long getTokenCount() {
        return tokenCount;
    }

    public long getPosition() {
        return position;
    }

    public Path getFile() {
        return file;
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }
}
