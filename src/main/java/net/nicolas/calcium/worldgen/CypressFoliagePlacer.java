package net.nicolas.calcium.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class CypressFoliagePlacer extends FoliagePlacer {

    private static final int MAX_LEAVES_ABOVE_LOG = 3;

    public static final MapCodec<CypressFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> foliagePlacerParts(instance)
        .and(IntProviders.codec(0, 24).fieldOf("trunk_height").forGetter(placer -> placer.trunkHeight))
        .apply(instance, CypressFoliagePlacer::new));

    private final IntProvider trunkHeight;

    public CypressFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider trunkHeight) {
        super(radius, offset);
        this.trunkHeight = trunkHeight;
    }

    @Override protected FoliagePlacerType<?> type() {
        return ModTrees.CYPRESS_FOLIAGE_PLACER;
    }

    @Override protected void createFoliage(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, int treeHeight, FoliageAttachment attachment, int foliageHeight, int leafRadius, int offset) {
        BlockPos top = attachment.pos();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean first = random.nextBoolean();
        boolean second = random.nextBoolean();
        boolean third = random.nextBoolean();
        for (int y = Math.min(offset, MAX_LEAVES_ABOVE_LOG - 1); y >= -foliageHeight - 5; y--) {
            if (y <= offset - 4 && y >= offset - 14) {
                this.placeLeavesRow(level, setter, random, config, top, 1, y, attachment.doubleTrunk());
            }

            if (y >= offset - 5) {
                boolean center = y <= offset - 3 || (y == offset ? first : y == offset - 1 ? first || second : first || second || third);
                if (center) {
                    this.place(level, setter, random, config, top, pos, 0, y, 0);
                }
            } else if (y >= offset - 10) {
                for (int dz = -1; dz <= 1; dz += 2) {
                    for (int dx = 1; dx >= -1; dx -= 2) {
                        if (random.nextBoolean()) {
                            this.place(level, setter, random, config, top, pos, dx, y, dz);
                        }
                    }
                }
            } else if (y >= offset - 13) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        boolean skip = (Math.abs(dx) > 1 || Math.abs(dz) > 1) && dx != 0 && dz != 0;
                        if (!skip) {
                            this.place(level, setter, random, config, top, pos, dx, y, dz);
                        }
                    }
                }
            }
        }
    }

    private void place(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, BlockPos top, BlockPos.MutableBlockPos pos, int dx, int dy, int dz) {
        pos.setWithOffset(top, dx, dy, dz);
        tryPlaceLeaf(level, setter, random, config, pos);
    }

    @Override public int foliageHeight(RandomSource random, int height, TreeFeature config) {
        return Math.max(8, height - this.trunkHeight.sample(random));
    }

    @Override protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return localX == range && localZ == range && range > 0;
    }

}