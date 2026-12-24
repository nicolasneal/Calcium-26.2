package net.nicolas.calcium.core.util;

import net.minecraft.core.BlockPos;

public final class CalciumTintVariation {

    private static final long HUE_SEED_SALT = 0x2545F4914F6CDD1DL;
    private static final long SATURATION_SEED_SALT = 0x6C62272E07BB0142L;

    public static final CalciumTintVariation GRASS = new CalciumTintVariation(7321L, 3, 0.8, 0.1, 0.75, 2.0F, 0.125, 0.0F);
    public static final CalciumTintVariation FOLIAGE = new CalciumTintVariation(2917L, 2, 0.35, 0.1, 0.55, 2.0F, 0.1, 0.01F);

    private final CalciumOctaveNoise brightnessNoise;
    private final CalciumOctaveNoise hueNoise;
    private final CalciumOctaveNoise saturationNoise;
    private final float maxHueShiftDegrees;
    private final double maxExponentShift;
    private final float maxSaturationShift;
    private final CalciumTintCache cache = new CalciumTintCache(this::compute);

    private CalciumTintVariation(long seed, int octaves, double persistence, double scale, double noiseExtreme, float maxHueShiftDegrees, double maxExponentShift, float maxSaturationShift) {
        this.brightnessNoise = new CalciumOctaveNoise(seed, octaves, persistence, scale, noiseExtreme);
        this.hueNoise = new CalciumOctaveNoise(seed ^ HUE_SEED_SALT, octaves, persistence, scale, noiseExtreme);
        this.saturationNoise = new CalciumOctaveNoise(seed ^ SATURATION_SEED_SALT, octaves, persistence, scale, noiseExtreme);
        this.maxHueShiftDegrees = maxHueShiftDegrees;
        this.maxExponentShift = maxExponentShift;
        this.maxSaturationShift = maxSaturationShift;
    }

    public int apply(BlockPos pos, int color) {
        return this.cache.apply(pos.getX(), 0, pos.getZ(), color);
    }

    private int compute(int blockX, int blockY, int blockZ, int color) {
        double x = blockX + 0.5;
        double z = blockZ + 0.5;

        float hueShift = this.hueNoise.sample(x, z) * this.maxHueShiftDegrees;
        double exponent = 1.0 + this.brightnessNoise.sample(x, z) * this.maxExponentShift;
        int tinted = CalciumTintMath.shiftHue(color, hueShift);

        if (this.maxSaturationShift > 0.0F) {
            tinted = CalciumTintMath.shiftSaturation(tinted, this.saturationNoise.sample(x, z) * this.maxSaturationShift);
        }

        return CalciumTintMath.raise(tinted, exponent);
    }

}