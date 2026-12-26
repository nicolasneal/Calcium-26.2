package net.nicolas.calcium.core.client.biomeblend.util;

public final class Random {

    private Random() {}

    public static int noise(int input, int seed) {
        int seededValue = (input ^ seed) + seed;
        int lcgResult = 214013 * seededValue + 2531011;
        return lcgResult >> 8;
    }

}