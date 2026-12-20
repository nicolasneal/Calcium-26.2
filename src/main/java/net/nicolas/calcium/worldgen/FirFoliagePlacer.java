package net.nicolas.calcium.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class FirFoliagePlacer extends FoliagePlacer {

    public static final MapCodec<FirFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> foliagePlacerParts(instance)
        .and(Codec.intRange(0, 8).fieldOf("bare_height").forGetter(placer -> placer.bareHeight))
        .and(Codec.intRange(2, 6).fieldOf("max_radius").forGetter(placer -> placer.maxRadius))
        .and(Codec.BOOL.fieldOf("young").orElse(false).forGetter(placer -> placer.young))
        .and(Codec.BOOL.fieldOf("droop").orElse(false).forGetter(placer -> placer.droop))
        .apply(instance, FirFoliagePlacer::new));

    private final int bareHeight;
    private final int maxRadius;
    private final boolean young;
    private final boolean droop;

    public FirFoliagePlacer(IntProvider radius, IntProvider offset, int bareHeight, int maxRadius, boolean young, boolean droop) {
        super(radius, offset);
        this.bareHeight = bareHeight;
        this.maxRadius = maxRadius;
        this.young = young;
        this.droop = droop;
    }

    @Override protected FoliagePlacerType<?> type() {
        return ModTrees.FIR_FOLIAGE_PLACER;
    }

    @Override protected void createFoliage(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, int treeHeight, FoliageAttachment attachment, int foliageHeight, int leafRadius, int offset) {
        BlockPos top = attachment.pos();
        if (attachment.radiusOffsetXZ() == 2) {
            this.placeLayer(level, setter, random, config, top, 1, 0, false, false);
            this.placeLayer(level, setter, random, config, top, 0, 0, false, false);
            this.placeLayer(level, setter, random, config, top, -1, 1, false, false);
            this.placeLayer(level, setter, random, config, top, -2, 1, false, false);
        } else if (attachment.radiusOffsetXZ() == 1) {
            this.placeDroop(level, setter, random, config, top);
        } else {
            TreeShape shape = TreeShape.current();
            int bare = FirTrunkPlacer.bare(shape, this.bareHeight);
            if (this.young) {
                this.placeYoung(level, setter, random, config, top, foliageHeight);
            } else {
                boolean thick = attachment.doubleTrunk();
                int radius = shape.radius(this.maxRadius, 2, 6);
                int trunkHeight = foliageHeight + bare;
                this.placeLayer(level, setter, random, config, top, 2, 0, thick, false);
                this.placeLayer(level, setter, random, config, top, 1, 0, thick, false);
                this.placeLayer(level, setter, random, config, top, 0, 1, thick, false);
                int tiers = FirTrunkPlacer.tierCount(trunkHeight, bare);
                for (int tier = 0; tier < tiers; tier++) {
                    int widest = FirTrunkPlacer.widestRadius(shape, tier, tiers, radius);
                    int bottom = FirTrunkPlacer.widestLayer(tier);
                    for (int layer = 0; layer < 3; layer++) {
                        int y = bottom + layer;
                        if (trunkHeight + y >= bare) {
                            this.placeLayer(level, setter, random, config, top, y, Math.max(1, widest - layer), thick, this.droop && layer == 0 && widest >= 3);
                        }
                    }
                }
            }
        }
    }

    private void placeYoung(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, BlockPos top, int foliageHeight) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int spire = random.nextInt(4) == 0 ? 2 : 3;
        this.placeCross(level, setter, random, config, top, pos, 0, 1);
        for (int y = 0; y < spire; y++) {
            this.place(level, setter, random, config, top, pos, 0, y, 0);
        }

        int bottom = -foliageHeight + 1;
        int wideStart = Math.round(bottom * 0.7F);
        for (int y = -1; y >= bottom; y--) {
            if (y == bottom) {
                this.placeCorners(level, setter, random, config, top, pos, y);
                this.placeCross(level, setter, random, config, top, pos, y, 1);
            } else if (y > wideStart) {
                this.placeCross(level, setter, random, config, top, pos, y, 1);
                this.placeCorners(level, setter, random, config, top, pos, y);
                if (random.nextInt(4) == 0) {
                    this.place(level, setter, random, config, top, pos, random.nextBoolean() ? 1 : -1, y + 1, random.nextBoolean() ? 1 : -1);
                }
            } else {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        this.place(level, setter, random, config, top, pos, dx, y, dz);
                    }
                }
                this.placeCross(level, setter, random, config, top, pos, y, 2);
                for (int side = -1; side <= 1; side += 2) {
                    for (int offsetSide = -1; offsetSide <= 1; offsetSide += 2) {
                        if (random.nextBoolean()) {
                            this.place(level, setter, random, config, top, pos, 2 * side, y, offsetSide);
                        }
                        if (random.nextBoolean()) {
                            this.place(level, setter, random, config, top, pos, offsetSide, y, 2 * side);
                        }
                    }
                }
            }
        }
    }

    private void placeCross(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, BlockPos top, BlockPos.MutableBlockPos pos, int y, int distance) {
        this.place(level, setter, random, config, top, pos, distance, y, 0);
        this.place(level, setter, random, config, top, pos, -distance, y, 0);
        this.place(level, setter, random, config, top, pos, 0, y, distance);
        this.place(level, setter, random, config, top, pos, 0, y, -distance);
    }

    private void placeCorners(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, BlockPos top, BlockPos.MutableBlockPos pos, int y) {
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                if (random.nextBoolean()) {
                    this.place(level, setter, random, config, top, pos, dx, y, dz);
                }
            }
        }
    }

    private void place(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, BlockPos top, BlockPos.MutableBlockPos pos, int dx, int dy, int dz) {
        pos.setWithOffset(top, dx, dy, dz);
        tryPlaceLeaf(level, setter, random, config, pos);
    }

    private void placeDroop(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, BlockPos tip) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        pos.setWithOffset(tip, 0, -1, 0);
        if (tryPlaceLeaf(level, setter, random, config, pos)) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) == 1 && random.nextInt(3) != 0) {
                        pos.setWithOffset(tip, dx, -1, dz);
                        tryPlaceLeaf(level, setter, random, config, pos);
                    }
                }
            }
            if (random.nextInt(3) != 0) {
                pos.setWithOffset(tip, 0, -2, 0);
                tryPlaceLeaf(level, setter, random, config, pos);
            }
        }
    }

    private void placeLayer(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, BlockPos top, int y, int layerRadius, boolean thick, boolean hanging) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int extra = thick ? 1 : 0;
        for (int dx = -layerRadius; dx <= layerRadius + extra; dx++) {
            for (int dz = -layerRadius; dz <= layerRadius + extra; dz++) {
                int ax = thick ? Math.min(Math.abs(dx), Math.abs(dx - 1)) : Math.abs(dx);
                int az = thick ? Math.min(Math.abs(dz), Math.abs(dz - 1)) : Math.abs(dz);
                boolean inside = layerRadius <= 1 ? ax + az <= layerRadius : ax * ax + az * az <= layerRadius * layerRadius + 1;
                if (inside && (layerRadius < 2 || ax * ax + az * az < (layerRadius - 1) * (layerRadius - 1) + 1 || random.nextInt(6) != 0)) {
                    int drop = 0;
                    if (hanging && ax * ax + az * az > (layerRadius - 1) * (layerRadius - 1)) {
                        drop = 1;
                    }
                    pos.setWithOffset(top, dx, y - drop, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                    if (hanging && drop == 1 && (ax == 0 || az == 0) && random.nextBoolean()) {
                        pos.setWithOffset(top, dx, y - 2, dz);
                        tryPlaceLeaf(level, setter, random, config, pos);
                    }
                }
            }
        }
    }

    @Override public int foliageHeight(RandomSource random, int height, TreeFeature config) {
        TreeShape shape = TreeShape.roll(random);
        int bare = this.young && height < 10 ? this.bareHeight : FirTrunkPlacer.bare(shape, this.bareHeight);
        return Math.max(1, height - bare);
    }

    @Override protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return false;
    }

}