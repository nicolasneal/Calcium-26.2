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

import java.util.List;
import java.util.function.BiConsumer;

public class BranchedTrunkPlacer extends TrunkPlacer {

    public static final MapCodec<BranchedTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> trunkPlacerParts(instance)
        .and(Codec.intRange(0, 12).fieldOf("branches").forGetter(placer -> placer.branches))
        .apply(instance, BranchedTrunkPlacer::new));

    private final int branches;

    public BranchedTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int branches) {
        super(baseHeight, heightRandA, heightRandB);
        this.branches = branches;
    }

    @Override protected TrunkPlacerType<?> type() {
        return ModTrees.BRANCHED_TRUNK_PLACER;
    }

    @Override public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, int treeHeight, BlockPos origin, TreeFeature tree) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), tree);
        for (int y = 0; y < treeHeight; y++) {
            this.placeLog(level, trunkSetter, random, origin.above(y), tree);
        }

        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        boolean clockwise = random.nextBoolean();
        for (int i = 0; i < Math.min(this.branches, treeHeight); i++) {
            Direction.Axis axis = side.getAxis();
            this.placeLog(level, trunkSetter, random, origin.above(treeHeight - 1 - i).relative(side), tree, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis));
            side = clockwise ? side.getClockWise() : side.getCounterClockWise();
        }

        return List.of(new FoliagePlacer.FoliageAttachment(origin.above(treeHeight), 0, 1, 1));
    }

}