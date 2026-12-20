package net.nicolas.calcium.core.client.biomeblend;

import net.nicolas.calcium.core.client.biomeblend.compat.CustomColorResolver;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.ColorResolver;

public final class ColorType {
    public static final int GRASS = 0;
    public static final int WATER = 1;
    public static final int FOLIAGE = 2;
    public static final int FIRST = 0;
    public static final int LAST = 2;

    public static int getColorTypeFromResolver(ColorResolver resolver) {
        int result;
        if (resolver == BiomeColors.GRASS_COLOR_RESOLVER) {
            result = 0;
        } else if (resolver == BiomeColors.WATER_COLOR_RESOLVER) {
            result = 1;
        } else if (resolver == BiomeColors.FOLIAGE_COLOR_RESOLVER) {
            result = 2;
        } else {
            result = CustomColorResolver.getColorType(resolver);
        }

        return result;
    }

}
