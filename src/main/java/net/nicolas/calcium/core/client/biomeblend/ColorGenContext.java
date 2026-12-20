package net.nicolas.calcium.core.client.biomeblend;

import net.nicolas.calcium.core.client.biomeblend.util.Array1c;
import net.nicolas.calcium.core.client.biomeblend.util.Array2c;
import net.nicolas.calcium.core.client.biomeblend.util.Array3c;
import net.nicolas.calcium.core.client.biomeblend.util.Array3i;

public final class ColorGenContext {
    public static final int INITIAL_COLOR_BITS_EXCLUSIVE = -1;
    public static final int INITIAL_COLOR_BITS_INCLUSIVE = 0;
    public final ColorConfig blendConfig;
    public int[] samples;
    public int blockMinX;
    public int blockMinY;
    public int blockMinZ;
    public int blockMaxX;
    public int blockMaxY;
    public int blockMaxZ;
    public int sampleMinX;
    public int sampleMinY;
    public int sampleMinZ;
    public int sampleMaxX;
    public int sampleMaxY;
    public int sampleMaxZ;
    public int sampleCountX;
    public int sampleCountY;
    public int sampleCountZ;
    public int sampleBlockMinX;
    public int sampleBlockMinZ;
    public int sampleBlockMaxX;
    public int sampleBlockMaxZ;
    public int sliceMinX;
    public int sliceMinY;
    public int sliceMinZ;
    public int sliceMaxX;
    public int sliceMaxY;
    public int sliceMaxZ;
    public int colorBitsExclusive;
    public int colorBitsInclusive;
    public float filterMultiplier;
    public float filterSupport;
    public float[] lineSamples;
    public float[] lineBuffer;
    public float[] lineSum;
    public float[] planeBuffer;
    public float[] planeSum;
    public int lineCount;
    public int planeCount;
    int[] output;
    int outputMinX;
    int outputMinY;
    int outputMinZ;
    int outputDimX;
    int outputDimY;
    int outputDimZ;
    int outputArrayDimX;
    int outputArrayDimY;

    public ColorGenContext(ColorConfig blendConfig) {
        this.blendConfig = blendConfig;
    }

    public void initSource(int blockMinX, int blockMinY, int blockMinZ, int blockDimX, int blockDimY, int blockDimZ) {
        this.resetColorBits();
        this.blockMinX = blockMinX;
        this.blockMinY = blockMinY;
        this.blockMinZ = blockMinZ;
        this.blockMaxX = blockMinX + blockDimX;
        this.blockMaxY = blockMinY + blockDimY;
        this.blockMaxZ = blockMinZ + blockDimZ;
        this.outputDimX = blockDimX;
        this.outputDimY = blockDimY;
        this.outputDimZ = blockDimZ;
        int blendMinX = this.blockMinX - this.blendConfig.blendRadius;
        int blendMinY = this.blockMinY - this.blendConfig.blendRadius;
        int blendMinZ = this.blockMinZ - this.blendConfig.blendRadius;
        int blendMaxX = this.blockMaxX + this.blendConfig.blendRadius;
        int blendMaxY = this.blockMaxY + this.blendConfig.blendRadius;
        int blendMaxZ = this.blockMaxZ + this.blendConfig.blendRadius;
        this.sampleMinX = this.blendConfig.floorBlockToSample(blendMinX);
        this.sampleMinY = this.blendConfig.floorBlockToSample(blendMinY);
        this.sampleMinZ = this.blendConfig.floorBlockToSample(blendMinZ);
        this.sampleMaxX = this.blendConfig.ceilBlockToSample(blendMaxX);
        this.sampleMaxY = this.blendConfig.ceilBlockToSample(blendMaxY);
        this.sampleMaxZ = this.blendConfig.ceilBlockToSample(blendMaxZ);
        this.sampleCountX = this.sampleMaxX - this.sampleMinX;
        this.sampleCountY = this.sampleMaxY - this.sampleMinY;
        this.sampleCountZ = this.sampleMaxZ - this.sampleMinZ;
        this.sampleBlockMinX = this.blendConfig.getBlockFromSample(this.sampleMinX);
        this.sampleBlockMinZ = this.blendConfig.getBlockFromSample(this.sampleMinZ);
        this.sampleBlockMaxX = this.blendConfig.getBlockFromSample(this.sampleMaxX);
        this.sampleBlockMaxZ = this.blendConfig.getBlockFromSample(this.sampleMaxZ);
        this.sliceMinX = this.blendConfig.getSliceFromSample(this.sampleMinX);
        this.sliceMinY = this.blendConfig.getSliceFromSample(this.sampleMinY);
        this.sliceMinZ = this.blendConfig.getSliceFromSample(this.sampleMinZ);
        this.sliceMaxX = this.blendConfig.getSliceFromSample(this.sampleMaxX + this.blendConfig.sliceSize - 1);
        this.sliceMaxY = this.blendConfig.getSliceFromSample(this.sampleMaxY + this.blendConfig.sliceSize - 1);
        this.sliceMaxZ = this.blendConfig.getSliceFromSample(this.sampleMaxZ + this.blendConfig.sliceSize - 1);
        int maxSamplesInFilter = this.blendConfig.blendDim + 2 * (this.blendConfig.sampleSize - 1) >> this.blendConfig.sampleSizeLog2;
        this.lineCount = maxSamplesInFilter;
        this.planeCount = maxSamplesInFilter;
        this.filterSupport = this.blendConfig.blendDim * this.blendConfig.blendDim * this.blendConfig.blendDim;
        this.filterMultiplier = 1.0F / this.filterSupport;
        this.ensureBufferCapacities();
    }

    public void initOutput(int[] output, int outputMinX, int outputMinY, int outputMinZ, int outputDataDimX, int outputDataDimY) {
        this.output = output;
        this.outputMinX = outputMinX;
        this.outputMinY = outputMinY;
        this.outputMinZ = outputMinZ;
        this.outputArrayDimX = outputDataDimX;
        this.outputArrayDimY = outputDataDimY;
    }

    public void releaseOutput() {
        this.output = null;
    }

    private void resetColorBits() {
        this.colorBitsExclusive = -1;
        this.colorBitsInclusive = 0;
    }

    public boolean isSolid() {
        return this.colorBitsExclusive == this.colorBitsInclusive;
    }

    public int getSingleColor() {
        int result = 0;
        if (this.isSolid()) {
            result = this.colorBitsExclusive;
        }

        return result;
    }

    public void setColorSample(int color, int index) {
        this.samples[index] = color;
        this.colorBitsExclusive &= color;
        this.colorBitsInclusive |= color;
    }

    private void ensureBufferCapacities() {
        this.samples = Array3i.ensureCapacity(this.samples, this.sampleCountX, this.sampleCountY, this.sampleCountZ);
        this.lineSamples = Array1c.ensureCapacity(this.lineSamples, this.sampleCountX);
        this.lineSum = Array1c.ensureCapacity(this.lineSum, this.outputDimX);
        this.lineBuffer = Array2c.ensureCapacity(this.lineBuffer, this.outputDimX, this.lineCount);
        this.planeSum = Array2c.ensureCapacity(this.planeSum, this.outputDimX, this.outputDimY);
        this.planeBuffer = Array3c.ensureCapacity(this.planeBuffer, this.outputDimX, this.outputDimY, this.planeCount);
    }

}
