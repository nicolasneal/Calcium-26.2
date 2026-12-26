package net.nicolas.calcium.core.client.biomeblend.util;

public final class Util {

    public static final boolean RUNTIME_FALSE = Boolean.getBoolean("calcium.biomeblend.never");

    private Util() {}

    public static int lowerBitMask32(int bitCount) {
        return (1 << bitCount) - 1;
    }

    public static long lowerBitMask64(int bitCount) {
        return (1L << bitCount) - 1L;
    }

    public static int lowerBits(int value, int bitCount) {
        return value & lowerBitMask32(bitCount);
    }

    public static long lowerBits(long value, int bitCount) {
        long mask = lowerBitMask64(bitCount);
        return value & mask;
    }

    public static int blockToChunk(int position) {
        return position >> 4;
    }

    public static int chunkToBlock(int chunk) {
        return chunk << 4;
    }

    public static int getBlockInChunk(int block) {
        return block & 15;
    }

}