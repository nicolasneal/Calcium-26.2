package net.nicolas.calcium.core.client.biomeblend;

import net.nicolas.calcium.core.client.biomeblend.BiomeBlendSettings;
import net.nicolas.calcium.core.client.biomeblend.cache.CacheConfig;

public final class ColorConfig {
    public static final ColorConfig[] blendConfigs = new ColorConfig[]{
        new ColorConfig(0, 4, 0, 0),
        new ColorConfig(1, 4, 0, 0),
        new ColorConfig(2, 3, 1, 0),
        new ColorConfig(3, 3, 1, 1),
        new ColorConfig(4, 3, 1, 0),
        new ColorConfig(5, 3, 1, 1),
        new ColorConfig(6, 2, 2, 2),
        new ColorConfig(7, 2, 2, 2),
        new ColorConfig(8, 2, 2, 0),
        new ColorConfig(9, 2, 2, 2),
        new ColorConfig(10, 2, 2, 2),
        new ColorConfig(11, 2, 2, 2),
        new ColorConfig(12, 2, 2, 0),
        new ColorConfig(13, 2, 2, 2),
        new ColorConfig(14, 2, 2, 2)
    };
    public final int blendRadius;
    public final int blendDim;
    public final int sampleSizeLog2;
    public final int sampleSize;
    public final int sliceSizeLog2;
    public final int sliceSize;
    public final int baseOffset;

    public ColorConfig(int blendRadius, int sliceSizeLog2, int sampleSizeLog2, int baseOffset) {
        this.blendRadius = blendRadius;
        this.blendDim = 2 * blendRadius + 1;
        this.sampleSizeLog2 = sampleSizeLog2;
        this.sampleSize = 1 << sampleSizeLog2;
        this.sliceSizeLog2 = sliceSizeLog2;
        this.sliceSize = 1 << sliceSizeLog2;
        this.baseOffset = baseOffset;
    }

    public static ColorConfig getCurrentConfig() {
        int blendRadius = BiomeBlendSettings.getBlendRadiusSetting();
        ColorConfig result;
        if (blendRadius >= 0 && blendRadius < blendConfigs.length) {
            result = blendConfigs[blendRadius];
        } else {
            result = blendConfigs[blendConfigs.length - 1];
        }

        return result;
    }

    public CacheConfig getSourceConfig() {
        return new CacheConfig(this.sliceSizeLog2, this.sampleSizeLog2, this.baseOffset, 2);
    }

    public CacheConfig getResultConfig() {
        return new CacheConfig(4, 0, 0, this.blendRadius + 2);
    }

    public int floorBlockToSample(int block) {
        return block - this.baseOffset >> this.sampleSizeLog2;
    }

    public int ceilBlockToSample(int block) {
        return this.floorBlockToSample(block + this.sampleSize - 1);
    }

    public int getBlockFromSample(int sample) {
        return (sample << this.sampleSizeLog2) + this.baseOffset;
    }

    public int getSampleFromSlice(int slice) {
        return slice << this.sliceSizeLog2;
    }

    public int getSliceFromSample(int sample) {
        return sample >> this.sliceSizeLog2;
    }

}
