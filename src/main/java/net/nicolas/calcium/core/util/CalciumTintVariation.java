package net.nicolas.calcium.core.util;

import net.minecraft.core.BlockPos;

import java.util.Arrays;

public final class CalciumTintVariation {

    private static final long HUE_SEED_SALT = 0x2545F4914F6CDD1DL;
    private static final long SATURATION_SEED_SALT = 0x6C62272E07BB0142L;
    private static final int CACHE_BITS = 10;
    private static final long EMPTY_KEY = Long.MIN_VALUE;

    public static final CalciumTintVariation GRASS = new CalciumTintVariation(7321L, 3, 0.8, 0.1, 0.75, 2.0F, 0.125, 0.0F);
    public static final CalciumTintVariation FOLIAGE = new CalciumTintVariation(2917L, 2, 0.35, 0.1, 0.55, 2.0F, 0.1, 0.01F);

    private final CalciumOctaveNoise brightnessNoise;
    private final CalciumOctaveNoise hueNoise;
    private final CalciumOctaveNoise saturationNoise;
    private final float maxHueShiftDegrees;
    private final double maxExponentShift;
    private final float maxSaturationShift;
    private final ThreadLocal<Cache> caches = ThreadLocal.withInitial(Cache::new);

    private CalciumTintVariation(long seed, int octaves, double persistence, double scale, double noiseExtreme, float maxHueShiftDegrees, double maxExponentShift, float maxSaturationShift) {
        this.brightnessNoise = new CalciumOctaveNoise(seed, octaves, persistence, scale, noiseExtreme);
        this.hueNoise = new CalciumOctaveNoise(seed ^ HUE_SEED_SALT, octaves, persistence, scale, noiseExtreme);
        this.saturationNoise = new CalciumOctaveNoise(seed ^ SATURATION_SEED_SALT, octaves, persistence, scale, noiseExtreme);
        this.maxHueShiftDegrees = maxHueShiftDegrees;
        this.maxExponentShift = maxExponentShift;
        this.maxSaturationShift = maxSaturationShift;
    }

    public int apply(BlockPos pos, int color) {

        long key = (long) pos.getX() << 32 | pos.getZ() & 0xFFFFFFFFL;
        Cache cache = this.caches.get();
        int slot = (int) ((key ^ key >>> 29) * 0x9E3779B97F4A7C15L >>> 64 - CACHE_BITS);

        if (cache.keys[slot] == key && cache.colors[slot] == color) {
            return cache.results[slot];
        }

        int result = this.compute(pos, color);
        cache.keys[slot] = key;
        cache.colors[slot] = color;
        cache.results[slot] = result;

        return result;
    }

    private int compute(BlockPos pos, int color) {

        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;

        float hueShift = this.hueNoise.sample(x, z) * this.maxHueShiftDegrees;
        double exponent = 1.0 + this.brightnessNoise.sample(x, z) * this.maxExponentShift;
        int tinted = CalciumTintMath.shiftHue(color, hueShift);

        if (this.maxSaturationShift > 0.0F) {
            tinted = CalciumTintMath.shiftSaturation(tinted, this.saturationNoise.sample(x, z) * this.maxSaturationShift);
        }

        return CalciumTintMath.raise(tinted, exponent);
    }

    private static final class Cache {

        private final long[] keys = new long[1 << CACHE_BITS];
        private final int[] colors = new int[1 << CACHE_BITS];
        private final int[] results = new int[1 << CACHE_BITS];

        private Cache() {
            Arrays.fill(this.keys, EMPTY_KEY);
        }

    }

}