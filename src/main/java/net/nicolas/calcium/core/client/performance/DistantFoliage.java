package net.nicolas.calcium.core.client.performance;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.nicolas.calcium.block.custom.GenericPlantBlock;
import net.nicolas.calcium.core.client.CalciumConfig;

public final class DistantFoliage {

    private static final int DETAIL_RADIUS = 8;
    private static final int UPDATE_RADIUS = 2;

    private static ClientLevel level;
    private static volatile SectionPos center;

    private DistantFoliage() {}

    public static boolean isDistant(BlockAndTintGetter level, BlockPos pos) {
        SectionPos center = DistantFoliage.center;
        return center != null && level != BlockAndTintGetter.EMPTY && isDistant(center, SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getY()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public static boolean isSmallPlant(BlockState state) {
        return (state.getBlock() instanceof VegetationBlock || state.getBlock() instanceof GenericPlantBlock) && state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
    }

    public static void tick(Minecraft minecraft) {
        SectionPos previous = center;
        boolean sameLevel = minecraft.level == level;
        level = minecraft.level;

        if (level == null || !CalciumConfig.simplifyDistantFoliage()) {
            center = null;

            if (level != null && sameLevel && previous != null) {
                minecraft.levelExtractor.allChanged();
            }

            return;
        }

        SectionPos current = SectionPos.of(minecraft.gameRenderer.mainCamera().position());

        if (sameLevel && previous != null && isNear(previous, current)) {
            return;
        }

        center = current;

        if (sameLevel && previous != null) {
            rebuildFoliage(minecraft, previous, current, previous);
            rebuildFoliage(minecraft, previous, current, current);
        } else if (sameLevel) {
            minecraft.levelExtractor.allChanged();
        }
    }

    private static void rebuildFoliage(Minecraft minecraft, SectionPos previous, SectionPos current, SectionPos around) {
        int minY = Math.max(level.getMinSectionY(), around.y() - DETAIL_RADIUS);
        int maxY = Math.min(level.getMaxSectionY(), around.y() + DETAIL_RADIUS);

        for (int x = around.x() - DETAIL_RADIUS; x <= around.x() + DETAIL_RADIUS; x++) {
            for (int z = around.z() - DETAIL_RADIUS; z <= around.z() + DETAIL_RADIUS; z++) {
                LevelChunk chunk = null;

                for (int y = minY; y <= maxY; y++) {
                    if (isDistant(around, x, y, z) || isDistant(previous, x, y, z) == isDistant(current, x, y, z)) {
                        continue;
                    }

                    if (chunk == null) {
                        chunk = level.getChunkSource().getChunkNow(x, z);

                        if (chunk == null) {
                            break;
                        }
                    }

                    if (hasFoliage(chunk.getSection(chunk.getSectionIndexFromSectionY(y)))) {
                        minecraft.levelExtractor.setSectionDirty(x, y, z);
                    }
                }
            }
        }
    }

    private static boolean hasFoliage(LevelChunkSection section) {
        return !section.hasOnlyAir() && section.maybeHas(state -> state.getBlock() instanceof LeavesBlock || isSmallPlant(state));
    }

    private static boolean isDistant(SectionPos center, int x, int y, int z) {
        int dx = x - center.x();
        int dy = y - center.y();
        int dz = z - center.z();
        return dx * dx + dy * dy + dz * dz > DETAIL_RADIUS * DETAIL_RADIUS;
    }

    private static boolean isNear(SectionPos first, SectionPos second) {
        return Math.abs(first.x() - second.x()) < UPDATE_RADIUS && Math.abs(first.y() - second.y()) < UPDATE_RADIUS && Math.abs(first.z() - second.z()) < UPDATE_RADIUS;
    }

}