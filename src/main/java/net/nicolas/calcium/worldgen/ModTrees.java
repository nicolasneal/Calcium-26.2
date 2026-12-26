package net.nicolas.calcium.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.nicolas.calcium.mixin.accessors.FoliagePlacerTypeInvoker;

public final class ModTrees {

    public static final FoliagePlacerType<DroopingFoliagePlacer> DROOPING_FOLIAGE_PLACER = register("drooping_foliage_placer", DroopingFoliagePlacer.CODEC);
    public static final TrunkPlacerType<BranchedTrunkPlacer> BRANCHED_TRUNK_PLACER = Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, Identifier.fromNamespaceAndPath("calcium", "branched_trunk_placer"), new TrunkPlacerType<>(BranchedTrunkPlacer.CODEC));

    public static final FoliagePlacerType<FirFoliagePlacer> FIR_FOLIAGE_PLACER = register("fir_foliage_placer", FirFoliagePlacer.CODEC);
    public static final TrunkPlacerType<FirTrunkPlacer> FIR_TRUNK_PLACER = Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, Identifier.fromNamespaceAndPath("calcium", "fir_trunk_placer"), new TrunkPlacerType<>(FirTrunkPlacer.CODEC));
    public static final TreeDecoratorType<CoverLogsDecorator> COVER_LOGS_DECORATOR = Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, Identifier.fromNamespaceAndPath("calcium", "cover_logs"), new TreeDecoratorType<>(CoverLogsDecorator.CODEC));

    public static final FoliagePlacerType<CypressFoliagePlacer> CYPRESS_FOLIAGE_PLACER = register("cypress_foliage_placer", CypressFoliagePlacer.CODEC);
    public static final FoliagePlacerType<LayeredFoliagePlacer> LAYERED_FOLIAGE_PLACER = register("layered_foliage_placer", LayeredFoliagePlacer.CODEC);
    public static final TreeDecoratorType<LeafBeehiveDecorator> LEAF_BEEHIVE_DECORATOR = Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE, Identifier.fromNamespaceAndPath("calcium", "leaf_beehive"), new TreeDecoratorType<>(LeafBeehiveDecorator.CODEC));

    private ModTrees() {}

    private static <P extends FoliagePlacer> FoliagePlacerType<P> register(String name, MapCodec<P> codec) {
        return Registry.register(BuiltInRegistries.FOLIAGE_PLACER_TYPE, Identifier.fromNamespaceAndPath("calcium", name), FoliagePlacerTypeInvoker.calcium$create(codec));
    }

    public static void initialize() {}

}