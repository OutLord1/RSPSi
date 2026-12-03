package com.rspsi;

import com.jagex.chunk.Chunk;
import com.jagex.util.MultiMapEncoder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class MapPackPair {

    final File leftFile;
    final File rightFile;
    private List<Chunk> chunks;
    private final int rightOriginX;

    MapPackPair(File leftFile, File rightFile) throws IOException {
        this.leftFile = leftFile;
        this.rightFile = rightFile;
        List<Chunk> left = read(leftFile);
        List<Chunk> right = read(rightFile);
        int leftMaxX = left.stream().mapToInt(chunk -> chunk.offsetX).max().getAsInt();
        int rightMaxX = right.stream().mapToInt(chunk -> chunk.offsetX).max().getAsInt();
        rightOriginX = Math.addExact(leftMaxX, 64);
        Math.addExact(Math.addExact(rightOriginX, rightMaxX), 64);
        chunks = new ArrayList<>(left.size() + right.size());
        chunks.addAll(left);
        for (Chunk chunk : right) {
            chunk.offsetX += rightOriginX;
            chunks.add(chunk);
        }
    }

    List<Chunk> takeChunks() {
        List<Chunk> combined = chunks;
        chunks = null;
        return combined;
    }

    private static List<Chunk> read(File file) throws IOException {
        List<Chunk> chunks = MultiMapEncoder.decode(Files.readAllBytes(file.toPath()));
        if (chunks.isEmpty()) {
            throw new IllegalArgumentException(file.getName() + " has no map regions.");
        }
        Set<Long> positions = new HashSet<>();
        for (Chunk chunk : chunks) {
            long position = ((long) chunk.offsetX << 32) | (chunk.offsetY & 0xffffffffL);
            if (chunk.offsetX < 0 || chunk.offsetY < 0 || !positions.add(position)) {
                throw new IllegalArgumentException(file.getName() + " has invalid or overlapping region coordinates.");
            }
        }
        return chunks;
    }

    byte[][] encode(List<Chunk> editedChunks) {
        List<Chunk> left = new ArrayList<>();
        List<Chunk> right = new ArrayList<>();
        for (Chunk chunk : editedChunks) {
            (chunk.offsetX < rightOriginX ? left : right).add(chunk);
        }
        return new byte[][] {MultiMapEncoder.encode(left), MultiMapEncoder.encode(right, rightOriginX)};
    }
}
