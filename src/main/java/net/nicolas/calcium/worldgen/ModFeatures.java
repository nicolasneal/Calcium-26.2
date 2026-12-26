package net.nicolas.calcium.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.nicolas.calcium.worldgen.feature.HugeStinkhorn;
import net.nicolas.calcium.worldgen.feature.LargeSeaPickle;
import net.nicolas.calcium.worldgen.feature.MossyBoulder;

public final class ModFeatures {

    public static final MapCodec<LargeSeaPickle> LARGE_SEA_PICKLE = register("large_sea_pickle", LargeSeaPickle.CODEC);
    public static final MapCodec<MossyBoulder> MOSSY_BOULDER = register("mossy_boulder", MossyBoulder.CODEC);
    public static final MapCodec<HugeStinkhorn> HUGE_STINKHORN = register("huge_stinkhorn", HugeStinkhorn.CODEC);

    private ModFeatures() {}

    private static <F extends Feature> MapCodec<F> register(String name, MapCodec<F> codec) {
        return Registry.register(BuiltInRegistries.FEATURE_TYPE, Identifier.fromNamespaceAndPath("calcium", name), codec);
    }

    public static void initialize() {}

}