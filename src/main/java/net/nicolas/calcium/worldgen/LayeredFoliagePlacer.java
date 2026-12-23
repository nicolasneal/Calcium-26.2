package net.nicolas.calcium.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.List;

public class LayeredFoliagePlacer extends FoliagePlacer {

    private static final int TOP_LAYER_HEIGHT = 2;

    public static final MapCodec<LayeredFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> foliagePlacerParts(instance)
        .and(Codec.list(Codec.list(Shape.CODEC)).fieldOf("designs").forGetter(placer -> placer.designs))
        .and(IntProviders.codec(0, 16).fieldOf("trunk_clearance").forGetter(placer -> placer.trunkClearance))
        .and(Codec.floatRange(0.0F, 1.0F).optionalFieldOf("corner_skip_chance", 0.25F).forGetter(placer -> placer.cornerSkipChance))
        .and(Codec.floatRange(0.0F, 1.0F).optionalFieldOf("small_corner_skip_chance", 0.5F).forGetter(placer -> placer.smallCornerSkipChance))
        .apply(instance, LayeredFoliagePlacer::new));

    private final List<List<Shape>> designs;
    private final IntProvider trunkClearance;
    private final float cornerSkipChance;
    private final float smallCornerSkipChance;

    public LayeredFoliagePlacer(IntProvider radius, IntProvider offset, List<List<Shape>> designs, IntProvider trunkClearance, float cornerSkipChance, float smallCornerSkipChance) {
        super(radius, offset);
        this.designs = designs;
        this.trunkClearance = trunkClearance;
        this.cornerSkipChance = cornerSkipChance;
        this.smallCornerSkipChance = smallCornerSkipChance;
    }

    @Override protected FoliagePlacerType<?> type() {
        return ModTrees.LAYERED_FOLIAGE_PLACER;
    }

    @Override protected void createFoliage(WorldGenLevel level, FoliageSetter setter, RandomSource random, TreeFeature config, int treeHeight, FoliageAttachment attachment, int foliageHeight, int leafRadius, int offset) {
        List<Shape> design = this.designs.get(random.nextInt(this.designs.size()));
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int lowest = this.trunkClearance.sample(random) - treeHeight;
        for (int layer = 0; layer < design.size(); layer++) {
            int y = TOP_LAYER_HEIGHT + offset - layer;
            if (y < lowest) {
                break;
            }

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    Shape shape = design.get(layer);
                    if (shape.contains(dx, dz) && !(shape.isCorner(dx, dz) && random.nextFloat() < (shape == Shape.PLUS ? this.smallCornerSkipChance : this.cornerSkipChance))) {
                        pos.setWithOffset(attachment.pos(), dx, y, dz);
                        tryPlaceLeaf(level, setter, random, config, pos);
                    }
                }
            }
        }
    }

    @Override public int foliageHeight(RandomSource random, int height, TreeFeature config) {
        return this.designs.stream().mapToInt(List::size).max().orElse(0);
    }

    @Override protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return false;
    }

    public enum Shape implements StringRepresentable {

        CENTER("center"),
        PLUS("plus"),
        SQUARE("square"),
        ROUNDED("rounded"),
        FULL("full");

        public static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        private final String name;

        Shape(String name) {
            this.name = name;
        }

        public boolean contains(int dx, int dz) {
            int x = Math.abs(dx);
            int z = Math.abs(dz);
            return switch (this) {
                case CENTER -> x + z == 0;
                case PLUS, SQUARE -> Math.max(x, z) <= 1;
                case ROUNDED -> Math.max(x, z) <= 2 && x + z < 4;
                case FULL -> true;
            };
        }

        public boolean isCorner(int dx, int dz) {
            int sum = Math.abs(dx) + Math.abs(dz);
            return switch (this) {
                case PLUS, SQUARE -> sum == 2;
                case ROUNDED -> sum == 3;
                case FULL -> sum == 4;
                default -> false;
            };
        }

        @Override public String getSerializedName() {
            return this.name;
        }

    }

}