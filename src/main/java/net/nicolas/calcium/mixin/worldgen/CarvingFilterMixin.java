package net.nicolas.calcium.mixin.worldgen;

import com.llamalad7.mixinextras.sugar.Local;
import net.nicolas.calcium.worldgen.density.ShoreDistanceFunction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class CarvingFilterMixin {

    @Unique
    private static final int PROTECTED_DEPTH = 23;

    @Unique
    private static final float BLOCKS_PER_DEPTH = 128.0F;

    @Inject(method = "generateCarvingMask", at = @At("RETURN"))
    private void calcium$keepCarversOutOfShores(CallbackInfoReturnable<CarvingMask> cir, @Local(argsOnly = true) ChunkAccess chunk, @Local(argsOnly = true) RandomState random) {
        CarvingMask mask = cir.getReturnValue();
        if (mask == null) {
            return;
        }

        NoiseRouter router = ((NoiseBasedChunkGenerator) (Object) this).generatorSettings().value().noiseRouter();
        DensitySampler continents = random.getSampler(router.continents());
        DensitySampler depth = random.getSampler(router.depth());
        SamplerContext context = SamplerContext.builder().build();
        int seaLevel = ((ChunkGenerator) (Object) this).getSeaLevel();
        ChunkPos pos = chunk.getPos();
        Integer[] floors = new Integer[16];

        mask.applyFilter((x, y, z) -> {
            int cell = (x >> 2) * 4 + (z >> 2);
            if (floors[cell] == null) {
                int blockX = pos.getMinBlockX() + (x & ~3) + 2;
                int blockZ = pos.getMinBlockZ() + (z & ~3) + 2;
                float continentalness = continents.sampleValue(context, blockX, 0, blockZ);
                if (continentalness < ShoreDistanceFunction.SHELF_EDGE || continentalness > ShoreDistanceFunction.COAST_EDGE) {
                    floors[cell] = Integer.MAX_VALUE;
                }
                else {
                    int surface = seaLevel + (int) (depth.sampleValue(context, blockX, seaLevel, blockZ) * BLOCKS_PER_DEPTH);
                    floors[cell] = Math.min(surface, seaLevel) - PROTECTED_DEPTH;
                }
            }
            return y < floors[cell];
        });
    }

}