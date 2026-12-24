package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PoolElementStructurePiece.class)
public abstract class PoolElementStructurePieceMixin {

    @Unique private static final int FLOATING_VEGETATION_BUFFER = 3;

    @Shadow @Final protected StructurePoolElement element;

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void calcium$removeFloatingVegetation(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGenerator, RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pos, CallbackInfo ci) {
        BoundingBox box = ((StructurePiece) (Object) this).getBoundingBox();
        boolean followsTerrain = this.element.getProjection() == StructureTemplatePool.Projection.TERRAIN_MATCHING;
        boolean[] vegetatedSections = calcium$findVegetatedSections(level.getChunk(chunkPos.x(), chunkPos.z()));
        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(box.minX(), chunkBox.minX()); x <= Math.min(box.maxX(), chunkBox.maxX()); x++) {
            for (int z = Math.max(box.minZ(), chunkBox.minZ()); z <= Math.min(box.maxZ(), chunkBox.maxZ()); z++) {
                int minY = box.minY();
                int maxY = box.maxY() + FLOATING_VEGETATION_BUFFER;
                if (followsTerrain) {
                    int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                    minY = surface - FLOATING_VEGETATION_BUFFER * 2;
                    maxY = surface + FLOATING_VEGETATION_BUFFER;
                }
                minY = Math.max(minY, level.getMinY());
                maxY = Math.min(maxY, level.getMaxY());
                for (int y = minY; y <= maxY; y++) {
                    if (!vegetatedSections[level.getSectionIndex(y)]) {
                        y = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(y), 15);
                        continue;
                    }
                    BlockState state = level.getBlockState(checkPos.set(x, y, z));
                    if (calcium$isVegetation(state.getBlock()) && !state.canSurvive(level, checkPos)) {
                        level.removeBlock(checkPos, false);
                    }
                }
            }
        }
    }

    @Unique private static boolean[] calcium$findVegetatedSections(ChunkAccess chunk) {
        LevelChunkSection[] sections = chunk.getSections();
        boolean[] vegetatedSections = new boolean[sections.length];
        for (int i = 0; i < sections.length; i++) {
            vegetatedSections[i] = sections[i].maybeHas(state -> calcium$isVegetation(state.getBlock()));
        }
        return vegetatedSections;
    }

    @Unique private static boolean calcium$isVegetation(Block block) {
        if (block instanceof CropBlock || block instanceof StemBlock || block instanceof PitcherCropBlock) {
            return false;
        }
        return block instanceof VegetationBlock || block instanceof SugarCaneBlock || block instanceof CactusBlock || block instanceof BambooStalkBlock || block instanceof SnowLayerBlock;
    }

}