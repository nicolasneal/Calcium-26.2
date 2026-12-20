package net.nicolas.calcium.core.client.biomeblend;

import net.minecraft.client.Minecraft;

public final class BiomeBlendSettings {

    public static final int MAX_RADIUS = 14;

    private BiomeBlendSettings() {
    }

    public static int getBlendRadiusSetting() {
        return Minecraft.getInstance().options.biomeBlendRadius().get();
    }

    public static void setBlendRadiusSetting(int blendRadius) {
        Minecraft.getInstance().options.biomeBlendRadius().set(blendRadius);
    }

}
