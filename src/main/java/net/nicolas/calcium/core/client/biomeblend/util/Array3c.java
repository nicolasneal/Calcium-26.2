package net.nicolas.calcium.core.client.biomeblend.util;

public final class Array3c {
    public static final int ELEMENT_SIZE = 3;

    public static int getArrayIndex(int dimX, int dimY, int x, int y, int z) {
        return 3 * (x + (y + z * dimY) * dimX);
    }

    public static int getStrideX() {
        return 3;
    }

    public static int getStrideY(int dimX) {
        return getStrideX() * dimX;
    }

    public static int getStrideZ(int dimX, int dimY) {
        return getStrideY(dimX) * dimY;
    }

    public static int getSize(int dimX, int dimY, int dimZ) {
        return 3 * dimX * dimY * dimZ;
    }

    public static float[] ensureCapacity(float[] value, int dimX, int dimY, int dimZ) {
        float[] result = value;
        int requiredSize = getSize(dimX, dimY, dimZ);
        if (value == null || value.length < requiredSize) {
            result = new float[requiredSize];
        }

        return result;
    }

}
