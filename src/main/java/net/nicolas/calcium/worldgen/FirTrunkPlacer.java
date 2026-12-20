package net.nicolas.calcium.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class FirTrunkPlacer extends TrunkPlacer {

    public static final MapCodec<FirTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> trunkPlacerParts(instance)
        .and(Codec.intRange(0, 8).fieldOf("bare_height").forGetter(placer -> placer.bareHeight))
        .and(Codec.intRange(2, 6).fieldOf("max_radius").forGetter(placer -> placer.maxRadius))
        .and(Codec.BOOL.fieldOf("thick").orElse(false).forGetter(placer -> placer.thick))
        .apply(instance, FirTrunkPlacer::new));

    private final int bareHeight;
    private final int maxRadius;
    private final boolean thick;

    public FirTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int bareHeight, int maxRadius, boolean thick) {
        super(baseHeight, heightRandA, heightRandB);
        this.bareHeight = bareHeight;
        this.maxRadius = maxRadius;
        this.thick = thick;
    }

    @Override protected TrunkPlacerType<?> type() {
        return ModTrees.FIR_TRUNK_PLACER;
    }

    @Override public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, int treeHeight, BlockPos origin, TreeFeature tree) {
        int width = this.thick ? 2 : 1;
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < width; dz++) {
                placeBelowTrunkBlock(level, trunkSetter, random, origin.offset(dx, -1, dz), tree);
                for (int y = 0; y < treeHeight; y++) {
                    this.placeLog(level, trunkSetter, random, origin.offset(dx, y, dz), tree);
                }
            }
        }

        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(origin.above(treeHeight), 0, this.thick));
        TreeShape shape = TreeShape.current();
        if (!this.thick && shape.secondTop() != null && treeHeight > 8 && this.maxRadius > 2) {
            Direction fork = shape.secondTop();
            BlockPos forkPos = origin.above(treeHeight - 3).relative(fork);
            this.placeLog(level, trunkSetter, random, forkPos, tree, state -> state.trySetValue(RotatedPillarBlock.AXIS, fork.getAxis()));
            this.placeLog(level, trunkSetter, random, forkPos.above(), tree);
            attachments.add(new FoliagePlacer.FoliageAttachment(forkPos.above(2), 2, false));
        }

        int bare = bare(shape, this.bareHeight);
        int radius = shape.radius(this.maxRadius, 2, 6);
        int tiers = tierCount(treeHeight, bare);
        Direction nextDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        boolean clockwise = random.nextBoolean();
        for (int tier = 0; tier < tiers; tier++) {
            int widest = widestRadius(shape, tier, tiers, radius);
            int length = widest - 2;
            Direction direction = nextDirection;
            nextDirection = clockwise ? nextDirection.getClockWise() : nextDirection.getCounterClockWise();
            if (length > 0 && this.maxRadius > 2) {
                int y = treeHeight + widestLayer(tier);
                if (y >= bare) {
                    BlockPos.MutableBlockPos cursor = this.origin(origin.above(y), direction, random).mutable();
                    int branchLength = shape.sideLength(direction, Math.max(1, length - (random.nextInt(3) == 0 ? 1 : 0)), 1, length);
                    for (int step = 0; step < branchLength; step++) {
                        cursor.move(direction);
                        this.placeLog(level, trunkSetter, random, cursor, tree, state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
                    }
                    attachments.add(new FoliagePlacer.FoliageAttachment(cursor.immutable(), 1, false));
                }
            }
        }

        return attachments;
    }

    private BlockPos origin(BlockPos base, Direction direction, RandomSource random) {
        if (!this.thick) {
            return base;
        }
        int side = random.nextInt(2);
        int x = direction.getAxis() == Direction.Axis.X ? (direction.getStepX() > 0 ? 1 : 0) : side;
        int z = direction.getAxis() == Direction.Axis.Z ? (direction.getStepZ() > 0 ? 1 : 0) : side;
        return base.offset(x, 0, z);
    }

    public static int tierCount(int trunkHeight, int bareHeight) {
        return Math.max(1, (trunkHeight - bareHeight) / 3);
    }

    public static int widestRadius(TreeShape shape, int tier, int tiers, int maxRadius) {
        return tiers <= 1 ? 2 : 2 + Math.round((maxRadius - 2) * shape.curve((float) tier / (tiers - 1)));
    }

    public static int bare(TreeShape shape, int bareHeight) {
        return Math.max(1, bareHeight + Math.round(shape.crownShift() * 10.0F));
    }

    public static int widestLayer(int tier) {
        return -1 - tier * 3 - 2;
    }

}