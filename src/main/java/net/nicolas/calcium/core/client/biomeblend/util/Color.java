package net.nicolas.calcium.core.client.biomeblend.util;

public final class Color {

    public static final int DEBUG_PINK = makeRGBAWithFullAlpha(255, 0, 255);
    private static final int ALMOST_ONE_BITS = 1065353215;
    private static final int MIN_SRGB_BITS = 956301312;
    private static final float[] SRGB_TO_LINEAR = new float[256];
    private static final int[] LINEAR_TO_SRGB = {
        7536653, 7995405, 8388621, 8847373, 9240589, 9699341, 10092557, 10551309,
        10944538, 11796506, 12648474, 13500442, 14286874, 15138842, 15990810, 16842778,
        17694771, 19398707, 21037107, 22741043, 24444979, 26148915, 27787315, 29491251,
        31195239, 34537575, 37945447, 41287783, 44695655, 48037991, 51445863, 54788199,
        58196174, 64946382, 71696590, 78446798, 85197006, 91947205, 98369724, 104530101,
        110559576, 121766210, 132317488, 142278944, 151716114, 160694534, 169279740, 177537266,
        185532875, 200540590, 214630805, 227869056, 240517486, 252510558, 263979344, 274923843,
        285672036, 305660478, 324469277, 342229505, 359006697, 374997459, 390332864, 405012911,
        419300145, 446038782, 471139026, 494797485, 517210765, 538575472, 559022678, 578617920,
        597623875, 633340926, 666829764, 698418066, 728367975, 756876097, 784204575, 810353408,
        835782064, 883426645, 928122119, 970261701, 1010238603, 1048314968, 1084752938, 1119683585,
        1153566616, 1217267486, 1276905142, 1333134941, 1386546704, 1437337036, 1485964687, 1532560729,
        1577847331, 1662781824, 1742407926, 1817512063, 1888749592, 1956644797, 2021459820, 2083718947
    };

    static {
        for (int i = 0; i < 256; i++) {
            SRGB_TO_LINEAR[i] = srgbToLinear(i / 255.0F);
        }
    }

    private Color() {}

    public static void srgbToOkLab(int color, float[] dest, int index) {
        float r = SRGB_TO_LINEAR[color >> 16 & 0xFF];
        float g = SRGB_TO_LINEAR[color >> 8 & 0xFF];
        float b = SRGB_TO_LINEAR[color & 0xFF];
        float l = 0.41222146F * r + 0.53633255F * g + 0.051445995F * b;
        float m = 0.2119035F * r + 0.6806995F * g + 0.10739696F * b;
        float s = 0.08830246F * r + 0.28171885F * g + 0.6299787F * b;
        float lRoot = (float) Math.cbrt(l);
        float mRoot = (float) Math.cbrt(m);
        float sRoot = (float) Math.cbrt(s);
        dest[index] = 0.21045426F * lRoot + 0.7936178F * mRoot - 0.004072047F * sRoot;
        dest[index + 1] = 1.9779985F * lRoot - 2.4285922F * mRoot + 0.4505937F * sRoot;
        dest[index + 2] = 0.025904037F * lRoot + 0.78277177F * mRoot - 0.80867577F * sRoot;
    }

    public static int okLabToRGBA(float lightness, float a, float b) {
        float lRoot = lightness + 0.39633778F * a + 0.21580376F * b;
        float mRoot = lightness - 0.105561346F * a - 0.06385417F * b;
        float sRoot = lightness - 0.08948418F * a - 1.2914855F * b;
        float l = lRoot * lRoot * lRoot;
        float m = mRoot * mRoot * mRoot;
        float s = sRoot * sRoot * sRoot;
        int red = linearToSrgbByte(4.0767417F * l - 3.3077116F * m + 0.23096994F * s);
        int green = linearToSrgbByte(-1.268438F * l + 2.6097574F * m - 0.34131938F * s);
        int blue = linearToSrgbByte(-0.0041960864F * l - 0.7034186F * m + 1.7076147F * s);
        return makeRGBAWithFullAlpha(red, green, blue);
    }

    private static int makeRGBAWithFullAlpha(int red, int green, int blue) {
        return (0xFF & red) << 16 | (0xFF & green) << 8 | 0xFF & blue | 0xFF000000;
    }

    private static float srgbToLinear(float color) {
        return color <= 0.040448237F ? color / 12.92F : (float) Math.pow((color + 0.055F) / 1.055F, 2.4F);
    }

    private static int linearToSrgbByte(float value) {
        float min = Float.intBitsToFloat(MIN_SRGB_BITS);
        float max = Float.intBitsToFloat(ALMOST_ONE_BITS);
        float clamped = !(value > min) ? min : Math.min(value, max);
        int bits = Float.floatToIntBits(clamped);
        int entry = LINEAR_TO_SRGB[bits - MIN_SRGB_BITS >>> 20];
        int bias = entry >>> 16 << 9;
        int scale = entry & 0xFFFF;
        int t = bits >>> 12 & 0xFF;
        return bias + scale * t >>> 16 & 0xFF;
    }

}