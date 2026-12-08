package org.stribog.dataset.serialization;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class TokenFileWriter implements AutoCloseable {

    private final OutputStream output;

    public TokenFileWriter(Path path) throws IOException {
        Files.createDirectories(path.getParent());

        this.output = new BufferedOutputStream(
                Files.newOutputStream(path), 1024 * 1024);
    }

    public void writeToken(int tokenId) throws IOException {

        output.write(tokenId & 0xFF);
        output.write((tokenId >>> 8) & 0xFF);
        output.write((tokenId >>> 16) & 0xFF);
        output.write((tokenId >>> 24) & 0xFF);
    }

    @Override
    public void close() throws IOException {
        output.close();
    }
}