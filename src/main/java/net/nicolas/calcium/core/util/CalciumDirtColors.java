package net.nicolas.calcium.core.util;

import net.minecraft.world.level.biome.BiomeSpecialEffects;

public final class CalciumDirtColors {

    public static final int DEFAULT_DIRT_COLOR = 0xBE885E;

    public static void put(BiomeSpecialEffects effects, int color) {
        ((DirtColorAccess) (Object) effects).calcium$setDirtColor(color);
    }

    public static int get(BiomeSpecialEffects effects) {
        return ((DirtColorAccess) (Object) effects).calcium$getDirtColor();
    }

    private CalciumDirtColors() {}

}