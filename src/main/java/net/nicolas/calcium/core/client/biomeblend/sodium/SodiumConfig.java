package net.nicolas.calcium.core.client.biomeblend.sodium;

import net.nicolas.calcium.core.client.biomeblend.BiomeBlendSettings;
import net.nicolas.calcium.core.client.biomeblend.ColorConfig;

public final class SodiumConfig {

    public static final ColorConfig[] CONFIGS = new ColorConfig[]{
        new ColorConfig(0, 4, 0, 0),
        new ColorConfig(1, 4, 0, 0),
        new ColorConfig(2, 3, 1, 0),
        new ColorConfig(3, 3, 1, 0),
        new ColorConfig(4, 3, 1, 0),
        new ColorConfig(5, 3, 1, 0),
        new ColorConfig(6, 2, 2, 0),
        new ColorConfig(7, 2, 2, 2),
        new ColorConfig(8, 2, 2, 2),
        new ColorConfig(9, 2, 2, 0),
        new ColorConfig(10, 2, 2, 0),
        new ColorConfig(11, 2, 2, 2),
        new ColorConfig(12, 2, 2, 2),
        new ColorConfig(12, 2, 2, 2),
        new ColorConfig(12, 2, 2, 2)
    };

    private SodiumConfig() {}

    public static ColorConfig getCurrentConfig() {
        int blendRadius = BiomeBlendSettings.getBlendRadiusSetting();
        ColorConfig result;
        if (blendRadius >= 0 && blendRadius < CONFIGS.length) {
            result = CONFIGS[blendRadius];
        } else {
            result = CONFIGS[CONFIGS.length - 1];
        }

        return result;
    }

}