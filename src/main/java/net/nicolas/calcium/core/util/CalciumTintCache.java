package net.nicolas.calcium.core.util;

import net.minecraft.core.BlockPos;

final class CalciumTintCache {

    private static final int BITS = 14;

    private final Entry[] entries = new Entry[1 << BITS];
    private final Tint tint;

    CalciumTintCache(Tint tint) {
        this.tint = tint;
    }

    int apply(int x, int y, int z, int color) {
        long pos = BlockPos.asLong(x, y, z);
        int slot = (int) ((pos ^ pos >>> 29) * 0x9E3779B97F4A7C15L >>> 64 - BITS);
        Entry entry = this.entries[slot];

        if (entry == null || entry.pos != pos || entry.color != color) {
            entry = new Entry(pos, color, this.tint.compute(x, y, z, color));
            this.entries[slot] = entry;
        }

        return entry.result;
    }

    @FunctionalInterface
    interface Tint {

        int compute(int x, int y, int z, int color);

    }

    private record Entry(long pos, int color, int result) {}

}