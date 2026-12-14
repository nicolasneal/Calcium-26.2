package net.nicolas.calcium.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.nicolas.calcium.worldgen.density.AnisotropicNoiseFunction;
import net.nicolas.calcium.worldgen.density.ArchipelagoFunction;
import net.nicolas.calcium.worldgen.density.BiomeWeirdnessFunction;
import net.nicolas.calcium.worldgen.density.RiverNetworkFunction;
import net.nicolas.calcium.worldgen.density.ShoreDistanceFunction;

public class ModDensityFunctions {

    public static final MapCodec<BiomeWeirdnessFunction> BIOME_WEIRDNESS = register("biome_weirdness", BiomeWeirdnessFunction.CODEC);
    public static final MapCodec<AnisotropicNoiseFunction> ANISOTROPIC_NOISE = register("anisotropic_noise", AnisotropicNoiseFunction.CODEC);
    public static final MapCodec<ShoreDistanceFunction> SHORE_DISTANCE = register("shore_distance", ShoreDistanceFunction.CODEC);
    public static final MapCodec<ArchipelagoFunction> ARCHIPELAGO = register("archipelago", ArchipelagoFunction.CODEC);
    public static final MapCodec<RiverNetworkFunction> RIVER = register("river", RiverNetworkFunction.CODEC);

    private static <F extends DensityFunction> MapCodec<F> register(String name, MapCodec<F> codec) {
        return Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Identifier.fromNamespaceAndPath("calcium", name), codec);
    }

    public static void initialize() {
    }

}