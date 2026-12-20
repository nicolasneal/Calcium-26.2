package net.nicolas.calcium.core.client.biomeblend.util;

public final class Array1c {
    public static final int ELEMENT_SIZE = 3;

    public static int getArrayIndex(int x) {
        return 3 * x;
    }

    public static int getSize(int dimX) {
        return 3 * dimX;
    }

    public static float[] ensureCapacity(float[] value, int dimX) {
        float[] result = value;
        int requiredSize = getSize(dimX);
        if (value == null || value.length < requiredSize) {
            result = new float[requiredSize];
        }

        return result;
    }

}
