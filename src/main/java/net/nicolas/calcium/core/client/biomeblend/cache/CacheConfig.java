package net.nicolas.calcium.core.client.biomeblend.cache;

public final class CacheConfig {
    public final int sampleSizeLog2;
    public final int sampleSize;
    public final int sliceSizeLog2;
    public final int sliceSize;
    public final int offset;
    public final int perimeter;

    public CacheConfig(int sliceSizeLog2, int sampleSizeLog2, int baseOffset, int perimeter) {
        this.sampleSizeLog2 = sampleSizeLog2;
        this.sampleSize = 1 << sampleSizeLog2;
        this.sliceSizeLog2 = sliceSizeLog2;
        this.sliceSize = 1 << sliceSizeLog2;
        this.offset = baseOffset;
        this.perimeter = perimeter;
    }

    public int floorBlockToSample(int block) {
        return block - this.offset >> this.sampleSizeLog2;
    }

    public int ceilBlockToSample(int block) {
        return this.floorBlockToSample(block + this.sampleSize - 1);
    }

    public int floorSampleToSlice(int sample) {
        return sample >> this.sliceSizeLog2;
    }

    public int ceilSampleToSlice(int sample) {
        return this.floorSampleToSlice(sample + this.sliceSize - 1);
    }

    public int floorBlockToSlice(int block) {
        int sample = this.floorBlockToSample(block);
        return this.floorSampleToSlice(sample);
    }

    public int ceilBlockToSlice(int block) {
        int sample = this.ceilBlockToSample(block);
        return this.ceilSampleToSlice(sample);
    }

    public int getSampleFromSlice(int slice) {
        return slice << this.sliceSizeLog2;
    }

}
