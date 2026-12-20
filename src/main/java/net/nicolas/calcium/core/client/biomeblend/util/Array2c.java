package net.nicolas.calcium.core.client.biomeblend.util;

public final class Array2c {
    public static final int ELEMENT_SIZE = 3;

    public static int getArrayIndex(int dimX, int x, int y) {
        return 3 * (x + y * dimX);
    }

    public static int getSize(int dimX, int dimY) {
        return 3 * dimX * dimY;
    }

    public static float[] ensureCapacity(float[] value, int dimX, int dimY) {
        float[] result = value;
        int requiredSize = getSize(dimX, dimY);
        if (value == null || value.length < requiredSize) {
            result = new float[requiredSize];
        }

        return result;
    }

}
