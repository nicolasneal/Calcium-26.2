package net.nicolas.calcium.worldgen.density;

final class ValueNoise {

    private static final long GOLDEN = 0x9E3779B97F4A7C15L;
    private static final long PRIME_X = 0xC2B2AE3D27D4EB4FL;

    private ValueNoise() {}

    static double sample(long salt, double x, double z, int stream) {
        int floorX = (int) Math.floor(x);
        int floorZ = (int) Math.floor(z);
        double fractionX = x - floorX;
        double fractionZ = z - floorZ;
        double smoothX = fractionX * fractionX * (3.0 - 2.0 * fractionX);
        double smoothZ = fractionZ * fractionZ * (3.0 - 2.0 * fractionZ);
        double low = unit(salt, floorX, floorZ, stream) + (unit(salt, floorX + 1, floorZ, stream) - unit(salt, floorX, floorZ, stream)) * smoothX;
        double high = unit(salt, floorX, floorZ + 1, stream) + (unit(salt, floorX + 1, floorZ + 1, stream) - unit(salt, floorX, floorZ + 1, stream)) * smoothX;
        return (low + (high - low) * smoothZ) * 2.0 - 1.0;
    }

    static double unit(long salt, int x, int z, int stream) {
        long hash = mix(salt + mix(x * GOLDEN + mix(z * PRIME_X + stream)));
        return (hash >>> 11) * 0x1.0p-53;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

}