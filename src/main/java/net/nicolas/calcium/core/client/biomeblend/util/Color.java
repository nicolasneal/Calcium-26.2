package net.nicolas.calcium.core.client.biomeblend.util;

public final class Color {
    public static final int DEBUG_PINK = makeRGBAWithFullAlpha(255, 0, 255);
    public static final float[] sRGBLUT = new float[256];
    static int[] fp32_to_srgb8_tab4;

    public static int makeRGBAWithFullAlpha(int R, int G, int B) {
        return (0xFF & R) << 16 | (0xFF & G) << 8 | 0xFF & B | 0xFF000000;
    }

    public static int RGBAGetR(int color) {
        return color >> 16 & 0xFF;
    }

    public static int RGBAGetG(int color) {
        return color >> 8 & 0xFF;
    }

    public static int RGBAGetB(int color) {
        return color & 0xFF;
    }

    public static float byteToNormalizedFloat(int color) {
        return (0xFF & color) / 255.0F;
    }

    public static byte normalizedFloatToByte(float color) {
        return (byte)Math.round(color * 255.0F);
    }

    public static float sRGBToLinear(float color) {
        float clamped = Math.max(Math.min(color, 1.0F), 0.0F);
        float result;
        if (clamped <= 0.040448237F) {
            result = color / 12.92F;
        } else {
            result = (float)Math.pow((clamped + 0.055F) / 1.055F, 2.4F);
        }

        return result;
    }

    public static float linearTosRGB(float color) {
        float clamped = Math.max(Math.min(color, 1.0F), 0.0F);
        float result;
        if (clamped <= 0.0031306685F) {
            result = clamped * 12.92F;
        } else {
            result = 1.055F * (float)Math.pow(clamped, 0.41666666F) - 0.055F;
        }

        return result;
    }

    public static float sRGBByteToLinearFloat(int color) {
        return sRGBLUT[0xFF & color];
    }

    public static byte linearFloatTosRGBByte(float in) {
        int almostone = 1065353215;
        int minval = 956301312;
        float almostoneF = Float.intBitsToFloat(1065353215);
        float minvalF = Float.intBitsToFloat(956301312);
        if (!(in > minvalF)) {
            in = minvalF;
        }

        if (in > almostoneF) {
            in = almostoneF;
        }

        int inBits = Float.floatToIntBits(in);
        int tab = fp32_to_srgb8_tab4[inBits - 956301312 >>> 20];
        int bias = tab >>> 16 << 9;
        int scale = tab & 65535;
        int t = inBits >>> 12 & 0xFF;
        return (byte)(bias + scale * t >>> 16);
    }

    public static void sRGBByteToOKLabs(int color, float[] dest, int index) {
        int rIn = RGBAGetR(color);
        int gIn = RGBAGetG(color);
        int bIn = RGBAGetB(color);
        float r = sRGBByteToLinearFloat(rIn);
        float g = sRGBByteToLinearFloat(gIn);
        float b = sRGBByteToLinearFloat(bIn);
        float l = 0.41222146F * r + 0.53633255F * g + 0.051445995F * b;
        float m = 0.2119035F * r + 0.6806995F * g + 0.10739696F * b;
        float s = 0.08830246F * r + 0.28171885F * g + 0.6299787F * b;
        float lRoot = (float)Math.cbrt(l);
        float mRoot = (float)Math.cbrt(m);
        float sRoot = (float)Math.cbrt(s);
        float LResult = 0.21045426F * lRoot + 0.7936178F * mRoot - 0.004072047F * sRoot;
        float aResult = 1.9779985F * lRoot - 2.4285922F * mRoot + 0.4505937F * sRoot;
        float bResult = 0.025904037F * lRoot + 0.78277177F * mRoot - 0.80867577F * sRoot;
        dest[index] = LResult;
        dest[index + 1] = aResult;
        dest[index + 2] = bResult;
    }

    public static void OKLabsTosRGBByte(float L, float a, float b, byte[] dest, int index) {
        float l_ = L + 0.39633778F * a + 0.21580376F * b;
        float m_ = L - 0.105561346F * a - 0.06385417F * b;
        float s_ = L - 0.08948418F * a - 1.2914855F * b;
        float l = l_ * l_ * l_;
        float m = m_ * m_ * m_;
        float s = s_ * s_ * s_;
        float rResult = 4.0767417F * l - 3.3077116F * m + 0.23096994F * s;
        float gResult = -1.268438F * l + 2.6097574F * m - 0.34131938F * s;
        float bResult = -0.0041960864F * l - 0.7034186F * m + 1.7076147F * s;
        int rByte = linearFloatTosRGBByte(rResult);
        int gByte = linearFloatTosRGBByte(gResult);
        int bByte = linearFloatTosRGBByte(bResult);
        dest[index] = (byte)rByte;
        dest[index + 1] = (byte)gByte;
        dest[index + 2] = (byte)bByte;
    }

    public static int OKLabsTosRGBAInt(float L, float a, float b) {
        float l_ = L + 0.39633778F * a + 0.21580376F * b;
        float m_ = L - 0.105561346F * a - 0.06385417F * b;
        float s_ = L - 0.08948418F * a - 1.2914855F * b;
        float l = l_ * l_ * l_;
        float m = m_ * m_ * m_;
        float s = s_ * s_ * s_;
        float rResult = 4.0767417F * l - 3.3077116F * m + 0.23096994F * s;
        float gResult = -1.268438F * l + 2.6097574F * m - 0.34131938F * s;
        float bResult = -0.0041960864F * l - 0.7034186F * m + 1.7076147F * s;
        int rByte = linearFloatTosRGBByte(rResult);
        int gByte = linearFloatTosRGBByte(gResult);
        int bByte = linearFloatTosRGBByte(bResult);
        return makeRGBAWithFullAlpha(rByte, gByte, bByte);
    }

    static {
        for (int i = 0; i < 256; i++) {
            float color = byteToNormalizedFloat(i);
            sRGBLUT[i] = sRGBToLinear(color);
        }

        fp32_to_srgb8_tab4 = new int[]{
            7536653,
            7995405,
            8388621,
            8847373,
            9240589,
            9699341,
            10092557,
            10551309,
            10944538,
            11796506,
            12648474,
            13500442,
            14286874,
            15138842,
            15990810,
            16842778,
            17694771,
            19398707,
            21037107,
            22741043,
            24444979,
            26148915,
            27787315,
            29491251,
            31195239,
            34537575,
            37945447,
            41287783,
            44695655,
            48037991,
            51445863,
            54788199,
            58196174,
            64946382,
            71696590,
            78446798,
            85197006,
            91947205,
            98369724,
            104530101,
            110559576,
            121766210,
            132317488,
            142278944,
            151716114,
            160694534,
            169279740,
            177537266,
            185532875,
            200540590,
            214630805,
            227869056,
            240517486,
            252510558,
            263979344,
            274923843,
            285672036,
            305660478,
            324469277,
            342229505,
            359006697,
            374997459,
            390332864,
            405012911,
            419300145,
            446038782,
            471139026,
            494797485,
            517210765,
            538575472,
            559022678,
            578617920,
            597623875,
            633340926,
            666829764,
            698418066,
            728367975,
            756876097,
            784204575,
            810353408,
            835782064,
            883426645,
            928122119,
            970261701,
            1010238603,
            1048314968,
            1084752938,
            1119683585,
            1153566616,
            1217267486,
            1276905142,
            1333134941,
            1386546704,
            1437337036,
            1485964687,
            1532560729,
            1577847331,
            1662781824,
            1742407926,
            1817512063,
            1888749592,
            1956644797,
            2021459820,
            2083718947
        };
    }

}
