package net.nicolas.calcium.mixin.worldgen;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.nicolas.calcium.worldgen.density.RiverNetworkFunction;
import net.nicolas.calcium.worldgen.density.ShoreDistanceFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Mixin(Structure.class)
public abstract class StructureMixin {

    @Unique private static final int SPACING = 4;

    @Unique private static final int VILLAGE_SPACING = 8;

    @Unique private static final float VILLAGE_RELIEF = 8.0F;

    @Unique private static final float BLOCKS_PER_DEPTH = 128.0F;

    @Unique private static final Set<ResourceKey<Structure>> SEA_STRUCTURES = Set.of(
        BuiltinStructures.SHIPWRECK,
        BuiltinStructures.SHIPWRECK_BEACHED,
        BuiltinStructures.OCEAN_MONUMENT,
        BuiltinStructures.OCEAN_RUIN_COLD,
        BuiltinStructures.OCEAN_RUIN_WARM,
        BuiltinStructures.RUINED_PORTAL_OCEAN
    );

    @Shadow public abstract GenerationStep.Decoration step();

    @ModifyReturnValue(method = "generate", at = @At("RETURN"))
    private StructureStart calcium$keepOffWater(StructureStart start, @Local(argsOnly = true) Holder<Structure> structure, @Local(argsOnly = true) ResourceKey<Level> level, @Local(argsOnly = true) ChunkGenerator generator, @Local(argsOnly = true) RandomState randomState) {
        if (start == null || level != Level.OVERWORLD || this.step() != GenerationStep.Decoration.SURFACE_STRUCTURES || !(generator instanceof NoiseBasedChunkGenerator noise)) {
            return start;
        }

        boolean atSea = structure.unwrapKey().filter(SEA_STRUCTURES::contains).isPresent();
        NoiseRouter router = noise.generatorSettings().value().noiseRouter();
        DensitySampler density = randomState.getSampler(router.finalDensity());
        DensitySampler continents = randomState.getSampler(router.continents());
        SamplerContext context = SamplerContext.builder().build();
        int water = generator.getSeaLevel() - 1;
        if (structure.is(StructureTags.VILLAGE) && !calcium$isFlat(start.getBoundingBox(), randomState.getSampler(router.depth()), context, generator.getSeaLevel())) {
            return null;
        }
        for (StructurePiece piece : start.getPieces()) {
            BoundingBox box = piece.getBoundingBox();
            for (int x = box.minX(); x < box.maxX() + SPACING; x += SPACING) {
                for (int z = box.minZ(); z < box.maxZ() + SPACING; z += SPACING) {
                    int sampleX = Math.min(x, box.maxX());
                    int sampleZ = Math.min(z, box.maxZ());
                    if (!atSea && continents.sampleValue(context, sampleX, 0, sampleZ) < ShoreDistanceFunction.COAST_EDGE || density.sampleValue(context, sampleX, water, sampleZ) == RiverNetworkFunction.WATER) {
                        return null;
                    }
                }
            }
        }
        return start;
    }

    @Unique private static boolean calcium$isFlat(BoundingBox box, DensitySampler depth, SamplerContext context, int seaLevel) {
        float lowest = Float.MAX_VALUE;
        float highest = -Float.MAX_VALUE;
        for (int x = box.minX(); x < box.maxX() + VILLAGE_SPACING; x += VILLAGE_SPACING) {
            for (int z = box.minZ(); z < box.maxZ() + VILLAGE_SPACING; z += VILLAGE_SPACING) {
                float height = depth.sampleValue(context, Math.min(x, box.maxX()), seaLevel, Math.min(z, box.maxZ())) * BLOCKS_PER_DEPTH;
                lowest = Math.min(lowest, height);
                highest = Math.max(highest, height);
                if (highest - lowest > VILLAGE_RELIEF) {
                    return false;
                }
            }
        }
        return true;
    }

}