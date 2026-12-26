package net.nicolas.calcium.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.nicolas.calcium.worldgen.placement.EveryColumn;
import net.nicolas.calcium.worldgen.placement.NoiseChance;

public final class ModPlacements {

    public static final MapCodec<EveryColumn> EVERY_COLUMN = register("every_column", EveryColumn.CODEC);
    public static final MapCodec<NoiseChance> NOISE_CHANCE = register("noise", NoiseChance.CODEC);

    private ModPlacements() {}

    private static <P extends PlacementModifier> MapCodec<P> register(String name, MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, Identifier.fromNamespaceAndPath("calcium", name), codec);
    }

    public static void initialize() {}

}