package org.example;

import java.util.Arrays;

@FunctionalInterface
interface Int2Consumer { void accept(int row, int col); }

public final class DirtyBuffer implements DirtyWriter {
    private int[] buf = new int[1024]; // packed (row<<16)|col
    private int size = 0;

    @Override
    public void write(int row, int col) {
        if (size == buf.length) buf = Arrays.copyOf(buf, buf.length << 1);
        buf[size++] = pack(row, col); // use your pack()
    }

    /** Iterate all entries (row,col) and clear in one pass (no list escapes). */
    public void forEachAndClear(Int2Consumer action) {
        for (int i = 0; i < size; i++) {
            int p = buf[i];
            action.accept(unpackRow(p), unpackCol(p)); // use your unpacks
        }
        size = 0; // logical clear
    }

    public int size() { return size; } // optional telemetry

    // ---- your helpers ----
    // Preconditions: 0 <= row, col <= 0xFFFF (65535)
    private static int pack(int row, int col) {
        if ((row | col) < 0 || row > 0xFFFF || col > 0xFFFF) {
            throw new IllegalArgumentException("out of range");
        }
        return (row << 16) | (col & 0xFFFF);
    }

    private static int unpackRow(int packed) { return packed >>> 16; }
    private static int unpackCol(int packed) { return packed & 0xFFFF; }
}
